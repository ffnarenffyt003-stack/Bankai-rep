package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "exercise_catalog")
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val primaryMuscle: String,
    val equipment: String,
    val difficulty: String,
    val instructions: String,
    val defaultSets: Int,
    val defaultReps: String,
    val restSeconds: Int
)

@Entity(tableName = "food_catalog")
data class FoodEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val servingDesc: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double
)

@Dao
interface ExerciseCatalogDao {
    @Query("SELECT * FROM exercise_catalog ORDER BY category, name")
    fun observeAll(): Flow<List<ExerciseEntity>>

    @Query("SELECT COUNT(*) FROM exercise_catalog")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ExerciseEntity>)
}

@Dao
interface FoodCatalogDao {
    @Query("SELECT * FROM food_catalog ORDER BY name")
    fun observeAll(): Flow<List<FoodEntity>>

    @Query("SELECT COUNT(*) FROM food_catalog")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<FoodEntity>)
}

@Database(
    entities = [ExerciseEntity::class, FoodEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HunterDatabase : RoomDatabase() {
    abstract fun exerciseCatalogDao(): ExerciseCatalogDao
    abstract fun foodCatalogDao(): FoodCatalogDao

    companion object {
        @Volatile
        private var INSTANCE: HunterDatabase? = null

        fun getInstance(context: Context): HunterDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HunterDatabase::class.java,
                    "hunter_ai_catalog.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class CatalogRepository(private val database: HunterDatabase) {
    val exercises: Flow<List<ExerciseEntity>> = database.exerciseCatalogDao().observeAll()
    val foods: Flow<List<FoodEntity>> = database.foodCatalogDao().observeAll()

    suspend fun ensureSeeded() {
        if (database.exerciseCatalogDao().count() == 0) {
            database.exerciseCatalogDao().insertAll(CatalogSeedData.exercises)
        }
        if (database.foodCatalogDao().count() == 0) {
            database.foodCatalogDao().insertAll(CatalogSeedData.foods)
        }
    }
}
