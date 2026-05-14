package com.mindmatrix.nammashaale.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mindmatrix.nammashaale.data.Asset

@Dao
interface AssetDao {

    @Insert
    suspend fun insertAsset(asset: Asset)

    @Query("SELECT * FROM assets ORDER BY id DESC")
    suspend fun getAllAssets(): List<Asset>

    @Delete
    suspend fun deleteAsset(asset: Asset)

    @Update
    suspend fun updateAsset(asset: Asset)

    @Query("SELECT * FROM assets WHERE assetName LIKE '%' || :query || '%' ORDER BY id DESC")
    suspend fun searchAssets(query: String): List<Asset>

    @Query("SELECT COUNT(*) FROM assets")
    suspend fun getTotalAssets(): Int

    @Query("SELECT COUNT(*) FROM assets WHERE `condition` LIKE '%repair%'")
    suspend fun getRepairAssets(): Int

    @Query("SELECT COUNT(*) FROM assets WHERE `condition` LIKE '%working%'")
    suspend fun getWorkingAssets(): Int
}