package com.ata.workmanagement.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.ata.workmanagement.repository.DeliverableRepository;
import com.ata.workmanagement.repository.MonthlyCapacityRepository;
import com.ata.workmanagement.repository.NotificationRepository;
import com.ata.workmanagement.repository.OrganizationRepository;
import com.ata.workmanagement.repository.TimeEntryRepository;
import com.ata.workmanagement.repository.UserRepository;
import com.ata.workmanagement.repository.WorkRequestRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = com.ata.workmanagement.WorkManagementApplication.class,
		properties = {"app.demo-data.enabled=true", "app.demo-data.password=DemoOnly2026!"})
@ActiveProfiles({"test", "dev"})
class DemoDataInitializerTest {

	@Autowired
	private DemoDataInitializer demoDataInitializer;

	@Autowired
	private OrganizationRepository organizationRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private WorkRequestRepository workRequestRepository;

	@Autowired
	private TimeEntryRepository timeEntryRepository;

	@Autowired
	private DeliverableRepository deliverableRepository;

	@Autowired
	private MonthlyCapacityRepository monthlyCapacityRepository;

	@Autowired
	private NotificationRepository notificationRepository;

	@Test
	void seedsDemoAccountsAndWorkDataOnlyOnce() {
		demoDataInitializer.run(new DefaultApplicationArguments(new String[0]));

		assertThat(organizationRepository.count()).isEqualTo(2);
		assertThat(userRepository.count()).isEqualTo(5);
		assertThat(workRequestRepository.count()).isEqualTo(3);
		assertThat(timeEntryRepository.count()).isEqualTo(3);
		assertThat(deliverableRepository.count()).isEqualTo(1);
		assertThat(monthlyCapacityRepository.count()).isEqualTo(1);
		assertThat(notificationRepository.count()).isEqualTo(1);
	}
}