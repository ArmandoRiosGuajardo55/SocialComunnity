package com.example.socialcomunnity.nube

import com.example.socialcomunnity.ui.figma.ComentarioUi
import com.example.socialcomunnity.ui.figma.NotiUi
import com.example.socialcomunnity.ui.figma.PostUi
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.google.firebase.messaging.FirebaseMessaging

/** Una cuenta de la comunidad, para buscar personas, mostrar fotos y contar seguidores. */
data class UsuarioNube(
    val uid: String,
    val nombre: String,
    val usuario: String,
    val bio: String,
    val foto: String,
    val siguiendo: List<String>
)

/** Datos del perfil de una cuenta, tal como están en la nube. */
data class PerfilNube(
    val nombre: String,
    val usuario: String,
    val bio: String,
    val notificaciones: Boolean,
    val privada: Boolean
)

/**
 * Toda la comunicación con Firebase vive aquí, para que las pantallas
 * no sepan nada de la nube. Colecciones de Firestore:
 *  - usuarios/{uid}      → perfil de cada cuenta
 *  - publicaciones/{id}  → publicaciones de toda la comunidad
 */
object Nube {

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    fun uidActual(): String = auth.currentUser?.uid ?: ""

    fun correoActual(): String = auth.currentUser?.email ?: ""

    // ------------------------------------------------------------ Sesión

    /** Avisa cada vez que alguien inicia o cierra sesión. Devuelve la función para dejar de escuchar. */
    fun escucharSesion(alCambiar: (uid: String, correo: String) -> Unit): () -> Unit {
        val escucha = FirebaseAuth.AuthStateListener { fa ->
            alCambiar(fa.currentUser?.uid ?: "", fa.currentUser?.email ?: "")
        }
        auth.addAuthStateListener(escucha)
        return { auth.removeAuthStateListener(escucha) }
    }

    fun cerrarSesion() {
        auth.signOut()
        // Este teléfono deja de recibir los avisos de la cuenta que se cerró
        FirebaseMessaging.getInstance().deleteToken()
    }

    /** Envía al correo un enlace para crear una contraseña nueva. [alTerminar] recibe null si salió bien. */
    fun recuperarContrasena(correo: String, alTerminar: (String?) -> Unit) {
        auth.sendPasswordResetEmail(correo.trim())
            .addOnSuccessListener { alTerminar(null) }
            .addOnFailureListener { alTerminar(traducir(it)) }
    }

    /** Guarda el token de este teléfono en la cuenta, para poder avisarle aunque la app esté cerrada. */
    fun guardarToken(token: String) {
        val uid = auth.currentUser?.uid ?: return
        db.collection("usuarios").document(uid).collection("tokens").document(token)
            .set(hashMapOf<String, Any>("creado" to FieldValue.serverTimestamp()))
    }

    /** Pide el token de este teléfono y lo guarda en la cuenta que tiene la sesión abierta. */
    fun registrarTokenDeEsteTelefono() {
        FirebaseMessaging.getInstance().token.addOnSuccessListener { guardarToken(it) }
    }

    /** [alTerminar] recibe null si todo salió bien, o el texto del error. */
    fun iniciarSesion(correo: String, contrasena: String, alTerminar: (String?) -> Unit) {
        auth.signInWithEmailAndPassword(correo.trim(), contrasena)
            .addOnSuccessListener { alTerminar(null) }
            .addOnFailureListener { alTerminar(traducir(it)) }
    }

    fun registrar(
        nombre: String,
        correo: String,
        contrasena: String,
        nacimiento: String,
        alTerminar: (String?) -> Unit
    ) {
        val correoLimpio = correo.trim()
        auth.createUserWithEmailAndPassword(correoLimpio, contrasena)
            .addOnSuccessListener { resultado ->
                val uid = resultado.user?.uid
                if (uid == null) {
                    alTerminar("No se pudo crear la cuenta. Inténtalo de nuevo.")
                    return@addOnSuccessListener
                }
                val datos = hashMapOf<String, Any>(
                    "nombre" to nombre.trim(),
                    "correo" to correoLimpio.lowercase(),
                    "usuario" to usuarioDesdeCorreo(correoLimpio),
                    "bio" to "",
                    "nacimiento" to nacimiento.trim(),
                    "notificaciones" to true,
                    "privada" to false,
                    "creado" to FieldValue.serverTimestamp()
                )
                db.collection("usuarios").document(uid).set(datos)
                    .addOnSuccessListener { alTerminar(null) }
                    .addOnFailureListener { alTerminar(traducir(it)) }
            }
            .addOnFailureListener { alTerminar(traducir(it)) }
    }

    fun cambiarContrasena(actual: String, nueva: String, alTerminar: (String?) -> Unit) {
        val usuario = auth.currentUser
        val correo = usuario?.email
        if (usuario == null || correo == null) {
            alTerminar("Tu sesión expiró. Vuelve a iniciar sesión.")
            return
        }
        // Firebase pide confirmar la contraseña actual antes de cambiarla
        usuario.reauthenticate(EmailAuthProvider.getCredential(correo, actual))
            .addOnSuccessListener {
                usuario.updatePassword(nueva)
                    .addOnSuccessListener { alTerminar(null) }
                    .addOnFailureListener { alTerminar(traducir(it)) }
            }
            .addOnFailureListener {
                alTerminar(
                    if (it is FirebaseAuthInvalidCredentialsException || it is FirebaseAuthInvalidUserException) {
                        "La contraseña actual es incorrecta."
                    } else {
                        traducir(it)
                    }
                )
            }
    }

    // ------------------------------------------------------------ Perfil

    /** Escucha el perfil en tiempo real. Devuelve la función para dejar de escuchar. */
    fun escucharPerfil(uid: String, alCambiar: (PerfilNube?) -> Unit): () -> Unit {
        val registro = db.collection("usuarios").document(uid)
            .addSnapshotListener { doc, _ ->
                if (doc != null && doc.exists()) {
                    alCambiar(
                        PerfilNube(
                            nombre = doc.getString("nombre") ?: "",
                            usuario = doc.getString("usuario") ?: "",
                            bio = doc.getString("bio") ?: "",
                            notificaciones = doc.getBoolean("notificaciones") ?: true,
                            privada = doc.getBoolean("privada") ?: false
                        )
                    )
                } else {
                    alCambiar(null)
                }
            }
        return { registro.remove() }
    }

    /** Guarda nombre y biografía, y pone el nombre nuevo en las publicaciones ya hechas. */
    fun guardarPerfil(uid: String, nombre: String, bio: String) {
        db.collection("usuarios").document(uid)
            .set(mapOf("nombre" to nombre, "bio" to bio), SetOptions.merge())
            .addOnSuccessListener {
                db.collection("publicaciones").whereEqualTo("autorUid", uid).get()
                    .addOnSuccessListener { consulta ->
                        if (!consulta.isEmpty) {
                            val lote = db.batch()
                            consulta.documents.forEach { lote.update(it.reference, "autorNombre", nombre) }
                            lote.commit()
                        }
                    }
            }
    }

    /** Guarda la dirección de la foto de perfil (ya subida a Cloudinary). */
    fun guardarFoto(uid: String, url: String) {
        db.collection("usuarios").document(uid)
            .set(mapOf("foto" to url), SetOptions.merge())
    }

    /** Las cuentas de la comunidad (hasta 200), en tiempo real. */
    fun escucharUsuarios(alCambiar: (List<UsuarioNube>) -> Unit): () -> Unit {
        val registro = db.collection("usuarios")
            .limit(200)
            .addSnapshotListener { consulta, _ ->
                if (consulta != null) {
                    alCambiar(
                        consulta.documents.map { doc ->
                            UsuarioNube(
                                uid = doc.id,
                                nombre = doc.getString("nombre") ?: "",
                                usuario = doc.getString("usuario") ?: "",
                                bio = doc.getString("bio") ?: "",
                                foto = doc.getString("foto") ?: "",
                                siguiendo = (doc.get("siguiendo") as? List<*>)
                                    ?.filterIsInstance<String>() ?: emptyList()
                            )
                        }
                    )
                }
            }
        return { registro.remove() }
    }

    /** Sigue o deja de seguir a otra cuenta. Al seguir, la otra persona recibe una notificación. */
    fun alternarSeguir(miUid: String, miNombre: String, otroUid: String, yaSigue: Boolean) {
        if (otroUid.isBlank() || otroUid == miUid) return
        val ref = db.collection("usuarios").document(miUid)
        if (yaSigue) {
            ref.update("siguiendo", FieldValue.arrayRemove(otroUid))
        } else {
            ref.update("siguiendo", FieldValue.arrayUnion(otroUid))
            notificar(otroUid, miUid, miNombre, "seguidor", "", "", "seguir_${miUid}_$otroUid")
        }
    }

    fun guardarAjuste(uid: String, campo: String, valor: Boolean) {
        db.collection("usuarios").document(uid)
            .set(mapOf(campo to valor), SetOptions.merge())
    }

    // ------------------------------------------------------------ Publicaciones

    fun publicar(
        uid: String,
        nombre: String,
        usuario: String,
        texto: String,
        mediaUrl: String = "",
        mediaTipo: String = ""
    ) {
        val datos = hashMapOf<String, Any>(
            "autorUid" to uid,
            "autorNombre" to nombre,
            "autorUsuario" to usuario,
            "texto" to texto,
            "mediaUrl" to mediaUrl,
            "mediaTipo" to mediaTipo,
            "fecha" to FieldValue.serverTimestamp(),
            "likes" to 0,
            "comentarios" to 0,
            "compartidos" to 0
        )
        db.collection("publicaciones").add(datos)
    }

    /** Borra una publicación (solo su autora o autor puede, por las reglas de Firestore). */
    fun eliminarPublicacion(id: String) {
        if (id.isBlank()) return
        db.collection("publicaciones").document(id).delete()
    }

    /** Las 50 publicaciones más recientes de la comunidad, en tiempo real. */
    fun escucharPublicaciones(uid: String, alCambiar: (List<PostUi>) -> Unit): () -> Unit {
        val registro = db.collection("publicaciones")
            .orderBy("fecha", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { consulta, _ ->
                if (consulta != null) {
                    alCambiar(consulta.documents.map { aPost(it, uid) })
                }
            }
        return { registro.remove() }
    }

    /** Trae una sola publicación (por ejemplo, al abrir una notificación de una publicación que ya no está en el feed). */
    fun obtenerPublicacion(id: String, uid: String, alTerminar: (PostUi?) -> Unit) {
        if (id.isBlank()) {
            alTerminar(null)
            return
        }
        db.collection("publicaciones").document(id).get()
            .addOnSuccessListener { doc -> alTerminar(if (doc.exists()) aPost(doc, uid) else null) }
            .addOnFailureListener { alTerminar(null) }
    }

    /**
     * Sigue una sola publicación en tiempo real (me gusta, comentarios...).
     * Entrega null si la publicación fue borrada. Devuelve la función para dejar de escuchar.
     */
    fun escucharPublicacion(id: String, uid: String, alCambiar: (PostUi?) -> Unit): () -> Unit {
        if (id.isBlank()) return {}
        val registro = db.collection("publicaciones").document(id)
            .addSnapshotListener { doc, _ ->
                if (doc != null) {
                    alCambiar(if (doc.exists()) aPost(doc, uid) else null)
                }
            }
        return { registro.remove() }
    }

    private fun aPost(doc: DocumentSnapshot, uid: String): PostUi {
        val fecha = doc.getTimestamp("fecha", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()
        val quienDioLike = (doc.get("meGusta") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
        return PostUi(
            usuario = doc.getString("autorNombre") ?: "Usuario",
            fecha = tiempoRelativo(fecha),
            texto = doc.getString("texto") ?: "",
            likes = quienDioLike.size,
            meGusta = uid in quienDioLike,
            comentarios = (doc.getLong("comentarios") ?: 0L).toInt(),
            compartidos = (doc.getLong("compartidos") ?: 0L).toInt(),
            id = doc.id,
            autorUid = doc.getString("autorUid") ?: "",
            mediaUrl = doc.getString("mediaUrl") ?: "",
            mediaTipo = doc.getString("mediaTipo") ?: ""
        )
    }

    // ------------------------------------------------------------ Me gusta y comentarios

    /** Da o quita el me gusta. Si es de otra persona, le avisa con una notificación. */
    fun alternarMeGusta(post: PostUi, uid: String, nombre: String) {
        if (post.id.isBlank()) return
        val ref = db.collection("publicaciones").document(post.id)
        if (post.meGusta) {
            ref.update("meGusta", FieldValue.arrayRemove(uid))
        } else {
            ref.update("meGusta", FieldValue.arrayUnion(uid))
            if (post.autorUid.isNotBlank() && post.autorUid != uid) {
                // Un solo aviso por persona y publicación, aunque quite y vuelva a dar me gusta
                notificar(post.autorUid, uid, nombre, "like", "", post.id, "like_${post.id}_$uid")
            }
        }
    }

    /** [respondeAUid]: si es una respuesta a un comentario, el uid de quien lo escribió (para avisarle). */
    fun comentar(post: PostUi, uid: String, nombre: String, texto: String, respondeAUid: String = "") {
        if (post.id.isBlank()) return
        val ref = db.collection("publicaciones").document(post.id)
        val refComentario = ref.collection("comentarios").document()
        val lote = db.batch()
        lote.set(
            refComentario,
            hashMapOf<String, Any>(
                "autorUid" to uid,
                "autorNombre" to nombre,
                "texto" to texto,
                "fecha" to FieldValue.serverTimestamp()
            )
        )
        lote.update(ref, "comentarios", FieldValue.increment(1))
        lote.commit()
        // A quien se responde le llega un aviso de "respuesta"
        if (respondeAUid.isNotBlank() && respondeAUid != uid) {
            notificar(respondeAUid, uid, nombre, "respuesta", texto.take(80), post.id, null, refComentario.id)
        }
        // A la autora o autor de la publicación, un aviso de "comentario" (sin duplicarlo si ya recibió el de respuesta)
        if (post.autorUid.isNotBlank() && post.autorUid != uid && post.autorUid != respondeAUid) {
            notificar(post.autorUid, uid, nombre, "comentario", texto.take(80), post.id, null, refComentario.id)
        }
    }

    /** Comentarios de una publicación, del más viejo al más nuevo, en tiempo real. */
    fun escucharComentarios(postId: String, alCambiar: (List<ComentarioUi>) -> Unit): () -> Unit {
        val registro = db.collection("publicaciones").document(postId)
            .collection("comentarios")
            .orderBy("fecha", Query.Direction.ASCENDING)
            .limit(200)
            .addSnapshotListener { consulta, _ ->
                if (consulta != null) {
                    alCambiar(
                        consulta.documents.map { doc ->
                            ComentarioUi(
                                id = doc.id,
                                autorUid = doc.getString("autorUid") ?: "",
                                autor = doc.getString("autorNombre") ?: "Usuario",
                                texto = doc.getString("texto") ?: "",
                                tiempo = tiempoRelativo(
                                    doc.getTimestamp("fecha", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()
                                )
                            )
                        }
                    )
                }
            }
        return { registro.remove() }
    }

    // ------------------------------------------------------------ Notificaciones

    private fun notificar(
        paraUid: String,
        deUid: String,
        deNombre: String,
        tipo: String,
        texto: String,
        postId: String,
        id: String?,
        comentarioId: String = ""
    ) {
        val datos = hashMapOf<String, Any>(
            "paraUid" to paraUid,
            "deUid" to deUid,
            "deNombre" to deNombre,
            "tipo" to tipo,
            "texto" to texto,
            "postId" to postId,
            "comentarioId" to comentarioId,
            "leida" to false,
            "fecha" to FieldValue.serverTimestamp()
        )
        val coleccion = db.collection("notificaciones")
        if (id != null) coleccion.document(id).set(datos) else coleccion.add(datos)
    }

    /** Las notificaciones de esta cuenta, de la más nueva a la más vieja, en tiempo real. */
    fun escucharNotificaciones(uid: String, alCambiar: (List<NotiUi>) -> Unit): () -> Unit {
        val registro = db.collection("notificaciones")
            .whereEqualTo("paraUid", uid)
            .limit(100)
            .addSnapshotListener { consulta, _ ->
                if (consulta != null) {
                    val ordenadas = consulta.documents.sortedByDescending {
                        it.getTimestamp("fecha", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.seconds ?: 0L
                    }
                    alCambiar(
                        ordenadas.map { doc ->
                            val texto = doc.getString("texto") ?: ""
                            NotiUi(
                                nombre = doc.getString("deNombre") ?: "Alguien",
                                texto = when (doc.getString("tipo")) {
                                    "comentario" -> "comentó: «$texto»"
                                    "respuesta" -> "respondió a tu comentario: «$texto»"
                                    "seguidor" -> "comenzó a seguirte."
                                    else -> "indicó que le gusta tu publicación."
                                },
                                tiempo = tiempoRelativo(
                                    doc.getTimestamp("fecha", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()
                                ),
                                nueva = !(doc.getBoolean("leida") ?: false),
                                id = doc.id,
                                deUid = doc.getString("deUid") ?: "",
                                tipo = doc.getString("tipo") ?: "",
                                postId = doc.getString("postId") ?: "",
                                comentarioId = doc.getString("comentarioId") ?: ""
                            )
                        }
                    )
                }
            }
        return { registro.remove() }
    }

    fun marcarLeidas(ids: List<String>) {
        if (ids.isEmpty()) return
        val lote = db.batch()
        ids.forEach { lote.update(db.collection("notificaciones").document(it), "leida", true) }
        lote.commit()
    }

    // ------------------------------------------------------------ Utilidades

    private fun usuarioDesdeCorreo(correo: String): String =
        correo.substringBefore("@").lowercase().filter { it.isLetterOrDigit() || it == '.' || it == '_' }

    private fun tiempoRelativo(fecha: Date?): String {
        if (fecha == null) return "Justo ahora"
        val minutos = (System.currentTimeMillis() - fecha.time) / 60_000
        return when {
            minutos < 1 -> "Justo ahora"
            minutos < 60 -> "Hace $minutos min"
            minutos < 24 * 60 -> "Hace ${minutos / 60} h"
            minutos < 48 * 60 -> "Ayer"
            else -> SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(fecha)
        }
    }

    private fun traducir(error: Exception): String = when (error) {
        is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos."
        is FirebaseAuthInvalidUserException -> "No existe una cuenta con ese correo."
        is FirebaseAuthUserCollisionException ->
            "Ese correo ya tiene una cuenta. Inicia sesión o recupera tu contraseña."
        is FirebaseAuthWeakPasswordException -> "La contraseña es muy débil. Usa al menos 6 caracteres."
        is FirebaseNetworkException -> "Sin conexión. Revisa tu internet e inténtalo de nuevo."
        is FirebaseAuthException -> when (error.errorCode) {
            "ERROR_OPERATION_NOT_ALLOWED" ->
                "El acceso con correo no está activado en Firebase (Authentication → Sign-in method)."
            "ERROR_INVALID_EMAIL" -> "El correo no es válido."
            "ERROR_TOO_MANY_REQUESTS" -> "Demasiados intentos. Espera un momento."
            else -> "Error de cuenta (${error.errorCode}): ${error.message}"
        }
        is FirebaseFirestoreException ->
            "Error de la base de datos (${error.code}). Revisa las reglas de Firestore."
        // Se muestra el detalle para poder encontrar la causa
        else -> "Algo salió mal (${error.javaClass.simpleName}): ${error.message}"
    }
}
