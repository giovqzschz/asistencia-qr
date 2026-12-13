package com.alan.asistenciaqr.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.alan.asistenciaqr.data.local.dao.AttendanceDao
import com.alan.asistenciaqr.data.local.dao.EmployeeDao
import com.alan.asistenciaqr.data.local.entity.AttendanceRecord
import com.alan.asistenciaqr.data.local.entity.Employee
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Base de datos Room. Es un singleton: toda la app usa la misma instancia.
 * Al crearse por primera vez, siembra 4 empleados de ejemplo para que el
 * admin tenga a quién ver en su lista. No se siembran asistencias: esas
 * las crea el empleado al escanear el QR.
 */
@Database(
    entities = [AttendanceRecord::class, Employee::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun attendanceDao(): AttendanceDao
    abstract fun employeeDao(): EmployeeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "asistencia_qr.db"
                ).addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Siembra en segundo plano para no bloquear el arranque.
                        CoroutineScope(Dispatchers.IO).launch {
                            getInstance(context).employeeDao().insertAll(
                                listOf(
                                    Employee("E001", "Ana López", "ana@empresa.com", "Desarrollo Android"),
                                    Employee("E002", "Bruno Díaz", "bruno@empresa.com", "Soporte"),
                                    Employee("E003", "Carmen Ruiz", "carmen@empresa.com", "Recursos Humanos"),
                                    Employee("E004", "Diego Torres", "diego@empresa.com", "Ventas")
                                )
                            )
                        }
                    }
                }).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
