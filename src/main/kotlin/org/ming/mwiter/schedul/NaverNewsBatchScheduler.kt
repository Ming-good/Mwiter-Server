package org.ming.mwiter.schedul

import org.ming.mwiter.api.common.util.log
import org.springframework.batch.core.Job
import org.springframework.batch.core.JobParametersBuilder
import org.springframework.batch.core.launch.JobLauncher
import org.springframework.stereotype.Component

@Component
class NaverNewsBatchScheduler(
    private val jobLauncher: JobLauncher,
    private val naverNewsCollectJob: Job
) {
    private val log = log()
    fun launchJob(trigger: String) {
        try {
            val jobParameters = JobParametersBuilder()
                .addLong("time", System.currentTimeMillis())
                .addString("trigger", trigger)
                .toJobParameters()

            val execution = jobLauncher.run(naverNewsCollectJob, jobParameters)
            log.info("Batch Job Status: ${execution.status}")
        } catch (e: Exception) {
            log.error("Batch Job Failed: ${e.message}", e)
        }
    }
}