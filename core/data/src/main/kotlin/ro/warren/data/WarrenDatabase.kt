package ro.warren.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ContentEntity::class], version = 1, exportSchema = false)
internal abstract class WarrenDatabase : RoomDatabase() {
    abstract fun content(): ContentDao

    companion object {
        fun create(context: Context): WarrenDatabase =
            Room.databaseBuilder(context, WarrenDatabase::class.java, "warren.db")
                // Pentru hackathon: la o schimbare de schemă pornim de la zero.
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
