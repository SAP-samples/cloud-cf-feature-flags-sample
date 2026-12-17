package com.sap.cloud.service.flags.demo.config;

import static org.hamcrest.CoreMatchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.sap.cloud.service.flags.demo.FeatureFlagsDemoApplication;
import com.sap.cloud.service.flags.demo.service.FeatureFlagsService;

@SpringBootTest(classes = FeatureFlagsDemoApplication.class)
@AutoConfigureMockMvc
public class SecurityHeadersFilterTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private FeatureFlagsService featureFlagsService;

	@Test
	public void testPage_HasClickjackingAndContentHeaders() throws Exception {
		mockMvc.perform(get("/")).andExpect(status().isOk())
				.andExpect(header().string("X-Frame-Options", "DENY"))
				.andExpect(header().string("X-Content-Type-Options", "nosniff"))
				.andExpect(header().string("Referrer-Policy", "no-referrer"))
				.andExpect(header().string("Content-Security-Policy", containsString("frame-ancestors 'none'")))
				.andExpect(header().string("Content-Security-Policy", containsString("script-src 'self'")));
	}

	@Test
	public void testStaticResource_HasSecurityHeaders() throws Exception {
		mockMvc.perform(get("/js/index.js")).andExpect(status().isOk())
				.andExpect(header().exists("Content-Security-Policy"))
				.andExpect(header().string("X-Frame-Options", "DENY"));
	}

	@Test
	public void testNotFound_HasSecurityHeaders() throws Exception {
		mockMvc.perform(get("/does-not-exist")).andExpect(status().isNotFound())
				.andExpect(header().exists("Content-Security-Policy"));
	}

	@Test
	public void testSecureRequest_HasHsts() throws Exception {
		mockMvc.perform(get("/").secure(true))
				.andExpect(header().string("Strict-Transport-Security", "max-age=31536000; includeSubDomains"));
	}

	@Test
	public void testInsecureRequest_HasNoHsts() throws Exception {
		mockMvc.perform(get("/")).andExpect(header().doesNotExist("Strict-Transport-Security"));
	}
}
