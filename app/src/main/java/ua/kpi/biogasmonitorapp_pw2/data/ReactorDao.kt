package ua.kpi.biogasmonitorapp_pw2.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReactorDao {
    @Query("SELECT * FROM biogas_reactors ORDER BY recordedAt DESC")
    fun getAllReactorsFlow(): Flow<List<ReactorEntity>>

    @Query("SELECT COUNT(*) FROM biogas_reactors")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReactor(reactor: ReactorEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reactors: List<ReactorEntity>)

    @Query("DELETE FROM biogas_reactors WHERE id = :reactorId")
    suspend fun deleteById(reactorId: String)

    @Query("DELETE FROM biogas_reactors")
    suspend fun clearAll()
}