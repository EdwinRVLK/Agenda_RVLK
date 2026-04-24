package com.example.agenda_rvlk.data
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.agenda_rvlk.data.dao.ClientDao
import com.example.agenda_rvlk.data.dao.EvidenceDao
import com.example.agenda_rvlk.data.dao.ServiceDao
import com.example.agenda_rvlk.data.entity.ClientEntity
import com.example.agenda_rvlk.data.entity.EvidenceEntity
import com.example.agenda_rvlk.data.entity.ServiceEntity

@Database(
    entities = [ClientEntity::class, ServiceEntity::class, EvidenceEntity::class],
    version = 3,
    exportSchema = false // Por ahora en falso, luego nos servirá para tus respaldos
)
abstract class RvlkDatabase : RoomDatabase() {

    abstract fun clientDao(): ClientDao
    abstract fun serviceDao(): ServiceDao
    abstract fun evidenceDao(): EvidenceDao

    companion object {
        @Volatile
        private var INSTANCE: RvlkDatabase? = null

        fun getDatabase(context: Context): RvlkDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RvlkDatabase::class.java,
                    "rvlk_tech_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}