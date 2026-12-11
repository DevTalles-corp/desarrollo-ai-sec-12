package com.devtalles.rental.catalog;

import com.devtalles.rental.TestcontainersConfiguration;
import com.devtalles.rental.catalog.repository.EquipmentRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Sql("/db/clean.sql")
class EquipmentScenarioTests {

	private static final String EQUIPMENT_REQUEST = """
		{
			"name": "Taladro",
			"serial": "TAL-001",
			"dailyRate": 25.50
		}
		""";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private EquipmentRepository equipmentRepository;

	@Test
	@DisplayName("E1: Dar de alta un equipo responde 201")
	void creatingEquipmentReturns201() throws Exception {
		createEquipment(EQUIPMENT_REQUEST)
			.andExpect(status().isCreated())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.id").isNumber())
			.andExpect(jsonPath("$.name").value("Taladro"))
			.andExpect(jsonPath("$.serial").value("TAL-001"))
			.andExpect(jsonPath("$.dailyRate").value(25.50))
			.andExpect(jsonPath("$.status").value("AVAILABLE"));

		assertThat(equipmentRepository.count()).isEqualTo(1);
	}

	@Test
	@DisplayName("E2: Rechazar un número de serie duplicado responde 409")
	void creatingEquipmentWithDuplicateSerialReturns409() throws Exception {
		createEquipment(EQUIPMENT_REQUEST)
			.andExpect(status().isCreated());

		createEquipment(EQUIPMENT_REQUEST)
			.andExpect(status().isConflict())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.status").value(409))
			.andExpect(jsonPath("$.detail").value("Ya existe un equipo con el número de serie TAL-001"));

		assertThat(equipmentRepository.count()).isEqualTo(1);
	}

	@Test
	@DisplayName("E7: Rechazar un alta sin nombre responde 400")
	void creatingEquipmentWithoutNameReturns400() throws Exception {
		String request = """
			{
				"name": "",
				"serial": "TAL-001",
				"dailyRate": 25.50
			}
			""";

		createEquipment(request)
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("La solicitud contiene datos inválidos"))
			.andExpect(jsonPath("$.errors.name").isNotEmpty());

		assertThat(equipmentRepository.count()).isZero();
	}

	@Test
	@DisplayName("E8: Rechazar un alta con la tarifa en cero responde 400")
	void creatingEquipmentWithZeroDailyRateReturns400() throws Exception {
		String request = """
			{
				"name": "Taladro",
				"serial": "TAL-001",
				"dailyRate": 0
			}
			""";

		createEquipment(request)
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("La solicitud contiene datos inválidos"))
			.andExpect(jsonPath("$.errors.dailyRate").isNotEmpty());

		assertThat(equipmentRepository.count()).isZero();
	}

	private ResultActions createEquipment(String request) throws Exception {
		return mockMvc.perform(post("/api/v1/equipment")
			.contentType(MediaType.APPLICATION_JSON)
			.content(request));
	}
}
