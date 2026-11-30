package com.vanta.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

object Role {
    const val WORKER = "TRABAJADOR"
    const val REQUESTER = "SOLICITANTE"
    const val COORDINATOR = "COORDINADOR"
}

/** Estados de un trabajo. Las solicitudes usan PENDIENTE / APROBADA / RECHAZADA. */
object Status {
    const val PENDIENTE = "PENDIENTE"     // esperando aprobación del coordinador
    const val APROBADO = "APROBADO"       // visible para los trabajadores
    const val ASIGNADO = "ASIGNADO"       // ya tiene trabajador
    const val FINALIZADO = "FINALIZADO"   // el trabajador lo marcó como terminado
    const val COMPLETADO = "COMPLETADO"   // el solicitante confirmó
    const val RECHAZADO = "RECHAZADO"

    const val APROBADA = "APROBADA"
    const val RECHAZADA = "RECHAZADA"
    const val TRABAJADOR_TERMINO = "TRABAJADOR_TERMINO"
}

data class CategoryInfo(val label: String, val keywords: String)

val Categories = listOf(
    CategoryInfo("Turnos", "coffee,cafe"),
    CategoryInfo("Mudanzas", "moving,boxes"),
    CategoryInfo("Mascotas", "dog,walking"),
    CategoryInfo("Eventos", "event,party"),
    CategoryInfo("Tutorías", "study,school"),
    CategoryInfo("Negocios", "store,shop"),
)

fun imageFor(category: String, seed: Int): String {
    val kw = Categories.firstOrNull { it.label == category }?.keywords ?: "work"
    return "https://loremflickr.com/640/400/$kw?lock=$seed"
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val role: String,
    val rating: Double,
    val completedJobs: Int,
    @ColumnInfo(defaultValue = "''") val photoUri: String = "",
)

@Entity(tableName = "jobs")
data class JobEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val category: String,
    val pay: Int,
    val startTime: String,
    val endTime: String,
    val urgent: Boolean,
    val placeName: String,
    val lat: Double?,
    val lon: Double?,
    val status: String,
    val requesterId: Long,
    val assignedWorkerId: Long? = null,
    val imageUrl: String,
    @ColumnInfo(defaultValue = "''") val jobDate: String = "",
    @ColumnInfo(defaultValue = "1") val workersNeeded: Int = 1,
    @ColumnInfo(defaultValue = "''") val photoUris: String = "",
    val workerLat: Double? = null,
    val workerLon: Double? = null,
)

@Entity(tableName = "applications")
data class ApplicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jobId: Long,
    val workerId: Long,
    val status: String,
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val targetUserId: Long,
    val authorUserId: Long,
    val rating: Int,
    val comment: String,
)

@Dao
abstract class VantaDao {
    @Query("SELECT * FROM users")
    abstract fun users(): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM users")
    abstract suspend fun userCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertUsers(users: List<UserEntity>)

    @Query("SELECT * FROM jobs ORDER BY urgent DESC, id DESC")
    abstract fun jobs(): Flow<List<JobEntity>>

    @Insert
    abstract suspend fun insertJob(job: JobEntity): Long

    @Insert
    abstract suspend fun insertJobs(jobs: List<JobEntity>)

    @Query("UPDATE jobs SET status = :status WHERE id = :id")
    abstract suspend fun setJobStatus(id: Long, status: String)

    @Query("UPDATE jobs SET status = :status, assignedWorkerId = COALESCE(assignedWorkerId, :workerId) WHERE id = :id")
    abstract suspend fun assignJob(id: Long, status: String, workerId: Long)

    @Query("SELECT * FROM jobs WHERE id = :id LIMIT 1")
    abstract suspend fun jobById(id: Long): JobEntity?

    @Query("SELECT COUNT(*) FROM applications WHERE jobId = :jobId AND status = 'APROBADA'")
    abstract suspend fun approvedWorkerCount(jobId: Long): Int

    @Query("UPDATE jobs SET workerLat = :lat, workerLon = :lon WHERE id = :id")
    abstract suspend fun updateWorkerLocation(id: Long, lat: Double, lon: Double)

    @Query("SELECT * FROM applications ORDER BY id DESC")
    abstract fun applications(): Flow<List<ApplicationEntity>>

    @Insert
    abstract suspend fun insertApplication(app: ApplicationEntity)

    @Insert
    abstract suspend fun insertApplications(apps: List<ApplicationEntity>)

    @Query("UPDATE applications SET status = :status WHERE id = :id")
    abstract suspend fun setApplicationStatus(id: Long, status: String)

    @Query("UPDATE applications SET status = :status WHERE jobId = :jobId AND id != :exceptId")
    abstract suspend fun setOtherApplicationsStatus(jobId: Long, exceptId: Long, status: String)

    @Query("UPDATE applications SET status = :status WHERE jobId = :jobId AND workerId = :workerId")
    abstract suspend fun setWorkerApplicationStatus(jobId: Long, workerId: Long, status: String)

    @Query("SELECT COUNT(*) FROM applications WHERE jobId = :jobId AND status IN ('APROBADA', 'TRABAJADOR_TERMINO')")
    abstract suspend fun assignedWorkerCount(jobId: Long): Int

    @Query("SELECT COUNT(*) FROM applications WHERE jobId = :jobId AND status = 'TRABAJADOR_TERMINO'")
    abstract suspend fun finishedWorkerCount(jobId: Long): Int

    @Query("UPDATE users SET completedJobs = completedJobs + 1 WHERE id = :id")
    abstract suspend fun incrementCompleted(id: Long)

    @Query("UPDATE users SET photoUri = :photoUri WHERE id = :id")
    abstract suspend fun updateUserPhoto(id: Long, photoUri: String)

    @Query("SELECT * FROM reviews WHERE targetUserId = :userId ORDER BY id DESC")
    abstract fun reviewsFor(userId: Long): Flow<List<ReviewEntity>>

    @Insert
    abstract suspend fun insertReview(review: ReviewEntity)

    @Query("UPDATE users SET rating = (SELECT AVG(rating) FROM reviews WHERE targetUserId = :userId) WHERE id = :userId")
    abstract suspend fun refreshUserRating(userId: Long)

    /** El coordinador elige a una persona: se aprueba su solicitud y se rechazan las demás. */
    @Transaction
    open suspend fun finishWorker(jobId: Long, workerId: Long) {
        setWorkerApplicationStatus(jobId, workerId, Status.TRABAJADOR_TERMINO)
        val assigned = assignedWorkerCount(jobId)
        val finished = finishedWorkerCount(jobId)
        if (assigned > 0 && finished >= assigned) setJobStatus(jobId, Status.FINALIZADO)
    }

    @Transaction
    open suspend fun assign(app: ApplicationEntity) {
        setApplicationStatus(app.id, Status.APROBADA)
        val job = jobById(app.jobId) ?: return
        val assignedCount = approvedWorkerCount(app.jobId)
        val nextStatus = if (assignedCount >= job.workersNeeded) Status.ASIGNADO else Status.APROBADO
        assignJob(app.jobId, nextStatus, app.workerId)
    }
}

@Database(
    entities = [UserEntity::class, JobEntity::class, ApplicationEntity::class, ReviewEntity::class],
    version = 4,
    exportSchema = false,
)
abstract class VantaDatabase : RoomDatabase() {
    abstract fun dao(): VantaDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE jobs ADD COLUMN jobDate TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE jobs ADD COLUMN workersNeeded INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE jobs ADD COLUMN photoUris TEXT NOT NULL DEFAULT ''")
                db.execSQL("CREATE TABLE IF NOT EXISTS reviews (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, targetUserId INTEGER NOT NULL, authorUserId INTEGER NOT NULL, rating INTEGER NOT NULL, comment TEXT NOT NULL)")
                db.execSQL("DELETE FROM applications WHERE jobId IN (SELECT id FROM jobs WHERE title IN ('Apoyo en cafetería','Ayuda en mudanza','Paseo de perros','Montaje de evento','Tutoría de matemáticas','Inventario de tienda'))")
                db.execSQL("DELETE FROM jobs WHERE title IN ('Apoyo en cafetería','Ayuda en mudanza','Paseo de perros','Montaje de evento','Tutoría de matemáticas','Inventario de tienda')")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN photoUri TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE jobs ADD COLUMN workerLat REAL")
                db.execSQL("ALTER TABLE jobs ADD COLUMN workerLon REAL")
            }
        }

        @Volatile
        private var instance: VantaDatabase? = null

        fun get(context: Context): VantaDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    VantaDatabase::class.java,
                    "vanta.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build().also { instance = it }
            }
    }
}

/** Datos de demostración (ficticios) para poder probar los tres roles. */
object Seed {
    const val REQUESTER_ID = 1L
    const val WORKER_ID = 2L
    const val COORDINATOR_ID = 3L

    val users = listOf(
        UserEntity(REQUESTER_ID, "Cafetería Luna", Role.REQUESTER, 4.8, 12),
        UserEntity(WORKER_ID, "Carlos Ramírez", Role.WORKER, 4.7, 9),
        UserEntity(COORDINATOR_ID, "Ana Torres", Role.COORDINATOR, 5.0, 0),
        UserEntity(4L, "Lucía Mendoza", Role.WORKER, 4.9, 15),
    )

    private fun job(
        title: String, desc: String, cat: String, pay: Int, start: String, end: String,
        urgent: Boolean, place: String, lat: Double, lon: Double, status: String, seed: Int,
    ) = JobEntity(
        title = title, description = desc, category = cat, pay = pay,
        startTime = start, endTime = end, urgent = urgent, placeName = place,
        lat = lat, lon = lon, status = status, requesterId = REQUESTER_ID,
        imageUrl = imageFor(cat, seed),
    )

    val jobs = listOf(
        job("Apoyo en cafetería", "Se necesita una persona para cubrir un turno de 4 horas por la tarde.",
            "Turnos", 350, "16:00", "20:00", true, "Zona Centro, Ciudad de México", 19.4326, -99.1332, Status.APROBADO, 1),
        job("Ayuda en mudanza", "Cargar y acomodar cajas y muebles pequeños en un departamento.",
            "Mudanzas", 600, "10:00", "14:00", false, "Coyoacán, Ciudad de México", 19.3467, -99.1617, Status.APROBADO, 2),
        job("Paseo de perros", "Pasear a dos perros pequeños por el parque cercano.",
            "Mascotas", 200, "18:00", "19:00", true, "Roma Norte, Ciudad de México", 19.4195, -99.1617, Status.APROBADO, 3),
        job("Montaje de evento", "Montaje de mesas y sillas y apoyo en recepción para un evento pequeño.",
            "Eventos", 500, "09:00", "13:00", false, "Polanco, Ciudad de México", 19.4330, -99.1900, Status.PENDIENTE, 4),
        job("Tutoría de matemáticas", "Apoyo escolar por horas para estudiante de secundaria.",
            "Tutorías", 250, "17:00", "19:00", false, "Del Valle, Ciudad de México", 19.3860, -99.1700, Status.APROBADO, 5),
        job("Inventario de tienda", "Contar y organizar mercancía en bodega.",
            "Negocios", 400, "08:00", "12:00", false, "Condesa, Ciudad de México", 19.4110, -99.1730, Status.PENDIENTE, 6),
    )
}
