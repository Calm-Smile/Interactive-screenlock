package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TrustedZoneDao {
    @Query("SELECT * FROM trusted_zones ORDER BY id DESC")
    fun getAllZones(): Flow<List<TrustedZoneEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertZone(zone: TrustedZoneEntity)

    @Update
    suspend fun updateZone(zone: TrustedZoneEntity)

    @Query("DELETE FROM trusted_zones WHERE id = :id")
    suspend fun deleteZoneById(id: Int)
}

@Dao
interface LockWidgetDao {
    @Query("SELECT * FROM lock_widgets WHERE surfaceMode = :surfaceMode ORDER BY zOrder ASC, id ASC")
    fun getWidgetsForSurface(surfaceMode: String): Flow<List<LockWidgetEntity>>

    @Query("SELECT COUNT(*) FROM lock_widgets WHERE surfaceMode = :surfaceMode")
    suspend fun countForSurface(surfaceMode: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWidget(widget: LockWidgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWidgets(widgets: List<LockWidgetEntity>)

    @Update
    suspend fun updateWidget(widget: LockWidgetEntity)

    @Query("DELETE FROM lock_widgets WHERE id = :id")
    suspend fun deleteWidgetById(id: Int)

    @Query("DELETE FROM lock_widgets WHERE surfaceMode = :surfaceMode")
    suspend fun clearSurface(surfaceMode: String)
}

@Dao
interface UnlockEventDao {
    @Query("SELECT * FROM unlock_events ORDER BY timestamp DESC LIMIT 40")
    fun getRecentEvents(): Flow<List<UnlockEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: UnlockEventEntity)

    @Query("DELETE FROM unlock_events")
    suspend fun clearAll()
}
