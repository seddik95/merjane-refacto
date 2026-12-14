package com.nimbleways.springboilerplate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Clock;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class ApplicationIntegrationTests {

	@Autowired
	private Clock clock;

	@Test
	void contextLoads() {
		assertNotNull(clock);
	}

}
