package com.bignerdranch.android.zd2_v8_yanitzki.presentation

import android.content.Context
import androidx.room.*

data class UserSession(val email: String, val password: String)
data class MealResponse(val recipes: List<MealDto>?)
data class MealDto(val id: Int, val name: String, val cuisine: String?)

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val mealId: String,
    val name: String,
    val category: String
)

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items")
    suspend fun getAll(): List<CartItem>

    @Insert
    suspend fun insert(item: CartItem)

    @Delete
    suspend fun delete(item: CartItem)
}

@Database(entities = [CartItem::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "wear_food_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}