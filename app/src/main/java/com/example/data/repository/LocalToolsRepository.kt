package com.example.data.repository

import com.example.data.local.BenchmarkDao
import com.example.data.local.BenchmarkEntity
import com.example.data.local.PcBuildDao
import com.example.data.local.PcBuildEntity
import com.example.data.local.SetupDao
import com.example.data.local.UpgradeHistoryEntity
import com.example.data.local.UserSetupEntity
import kotlinx.coroutines.flow.Flow

class LocalToolsRepository(
    private val pcBuildDao: PcBuildDao,
    private val benchmarkDao: BenchmarkDao,
    private val setupDao: SetupDao
) {
    val builds: Flow<List<PcBuildEntity>> = pcBuildDao.observeAll()
    val benchmarks: Flow<List<BenchmarkEntity>> = benchmarkDao.observeAll()
    val setups: Flow<List<UserSetupEntity>> = setupDao.observeSetups()
    val upgradeHistory: Flow<List<UpgradeHistoryEntity>> = setupDao.observeAllUpgrades()

    suspend fun saveBuild(build: PcBuildEntity): Long = pcBuildDao.insert(build)
    suspend fun deleteBuild(id: Long) = pcBuildDao.deleteById(id)

    suspend fun saveBenchmark(record: BenchmarkEntity): Long = benchmarkDao.insert(record)
    suspend fun deleteBenchmark(id: Long) = benchmarkDao.deleteById(id)

    suspend fun saveSetup(setup: UserSetupEntity, makeActive: Boolean = false): Long {
        if (makeActive) setupDao.clearActiveFlags()
        return setupDao.insertSetup(setup.copy(isActive = makeActive || setup.isActive))
    }

    suspend fun updateSetup(setup: UserSetupEntity) {
        setupDao.updateSetup(setup.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun setActiveSetup(id: Long) {
        setupDao.clearActiveFlags()
        setupDao.setActive(id)
    }

    suspend fun deleteSetup(id: Long) = setupDao.deleteSetup(id)

    suspend fun addUpgradeLog(entry: UpgradeHistoryEntity): Long = setupDao.insertUpgrade(entry)
    suspend fun deleteUpgradeLog(id: Long) = setupDao.deleteUpgrade(id)
}
