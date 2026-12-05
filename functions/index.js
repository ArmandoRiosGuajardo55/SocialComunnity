// Envía un aviso push al teléfono de una persona cada vez que se crea una notificación para ella
// (me gusta, comentario, respuesta o nuevo seguidor). La app guarda los tokens de cada teléfono en
// usuarios/{uid}/tokens.

const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");

initializeApp();

// Mismo texto que muestra la app dentro de la pantalla de notificaciones
function cuerpoDelAviso(noti) {
  const nombre = noti.deNombre || "Alguien";
  const texto = noti.texto || "";
  switch (noti.tipo) {
    case "comentario":
      return `${nombre} comentó: «${texto}»`;
    case "respuesta":
      return `${nombre} respondió a tu comentario: «${texto}»`;
    case "seguidor":
      return `${nombre} comenzó a seguirte.`;
    default:
      return `${nombre} indicó que le gusta tu publicación.`;
  }
}

exports.enviarAvisoPush = onDocumentCreated("notificaciones/{notiId}", async (event) => {
  const noti = event.data && event.data.data();
  if (!noti || !noti.paraUid) return;

  const db = getFirestore();
  const usuario = await db.collection("usuarios").doc(noti.paraUid).get();

  // Si la persona apagó las notificaciones en Configuración, no se le envía nada
  if (!usuario.exists || usuario.get("notificaciones") === false) return;

  const tokens = await db.collection("usuarios").doc(noti.paraUid).collection("tokens").get();
  if (tokens.empty) return;

  const respuesta = await getMessaging().sendEachForMulticast({
    tokens: tokens.docs.map((doc) => doc.id),
    data: {
      notiId: event.params.notiId,
      titulo: "Social Community",
      cuerpo: cuerpoDelAviso(noti),
      tipo: noti.tipo || "",
      postId: noti.postId || "",
    },
    android: { priority: "high" },
  });

  // Se borran los tokens que ya no sirven (app desinstalada, sesión cerrada...)
  const limpieza = [];
  respuesta.responses.forEach((r, i) => {
    const codigo = r.error && r.error.code;
    if (
      codigo === "messaging/registration-token-not-registered" ||
      codigo === "messaging/invalid-registration-token"
    ) {
      limpieza.push(tokens.docs[i].ref.delete());
    }
  });
  await Promise.all(limpieza);
});
