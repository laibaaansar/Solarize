package no.uio.ifi.in2000.team39.data.settingsForDatabase.dao

import androidx.room.*
import no.uio.ifi.in2000.team39.model.databaseEntities.RoofEntity

@Dao
interface RoofDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoofSurface(roofSurface: RoofEntity): Long

    @Query("SELECT * FROM roof_surface_table WHERE homeId = :homeId ORDER BY roofNumber ASC")
    suspend fun getAllRoofSurfacesForHome(homeId: Int): List<RoofEntity>

    @Query("SELECT * FROM roof_surface_table WHERE id = :roofSurfaceId")
    suspend fun getRoofSurfaceById(roofSurfaceId: Int): RoofEntity?

    @Delete
    suspend fun deleteRoofSurface(roofSurface: RoofEntity)

    @Query("DELETE FROM roof_surface_table WHERE homeId = :homeId")
    suspend fun deleteAllRoofSurfacesForHome(homeId: Int)
}