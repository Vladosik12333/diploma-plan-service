package by.vb.diplomaplanservice.config;

import by.vb.diplomaplanservice.constant.PlanConstants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;

@Configuration
public class AsyncConfig {
	@Bean(PlanConstants.PLAN_GENERATION_EXECUTOR)
	public SimpleAsyncTaskExecutor planGenerationExecutor() {
		final SimpleAsyncTaskExecutor executor = new SimpleAsyncTaskExecutor(
				PlanConstants.PLAN_GENERATION_THREAD_PREFIX);

		executor.setVirtualThreads(true);

		return executor;
	}
}
