package com.devtalles.rental.rental;

import com.devtalles.rental.TestcontainersConfiguration;
import com.devtalles.rental.rental.repository.RentalRepository;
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

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Sql("/db/clean.sql")
class RentalScenarioTests {

	private static final String EQUIPMENT_REQUEST = """
		{
			"name": "Taladro",
			"serial": "TAL-001",
			"dailyRate": 100
		}
		""";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private RentalRepository rentalRepository;

	@Test
	@DisplayName("E1: Alquilar un equipo del catálogo responde 201")
	void rentingCatalogEquipmentByDayReturns201() throws Exception {
		createEquipment()
			.andExpect(status().isCreated());
		LocalDate startDate = LocalDate.now().plusDays(1);
		LocalDate endDate = startDate.plusDays(2);

		createRental(rentalRequest(1L, startDate, endDate))
			.andExpect(status().isCreated())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.id").isNumber())
			.andExpect(jsonPath("$.equipmentId").value(1))
			.andExpect(jsonPath("$.startDate").value(startDate.toString()))
			.andExpect(jsonPath("$.endDate").value(endDate.toString()))
			.andExpect(jsonPath("$.pricingMode").value("DAILY"))
			.andExpect(jsonPath("$.amount").value(300));

		assertThat(rentalRepository.count()).isEqualTo(1);
	}

	@Test
	@DisplayName("E2: Cobrar un alquiler por semana responde 201")
	void rentingEquipmentForTenDaysChargesWeeklyRateAndReturns201() throws Exception {
		createEquipment()
			.andExpect(status().isCreated());
		LocalDate startDate = LocalDate.now().plusDays(1);
		LocalDate endDate = startDate.plusDays(9);

		createRental(rentalRequest(1L, startDate, endDate))
			.andExpect(status().isCreated())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.id").isNumber())
			.andExpect(jsonPath("$.equipmentId").value(1))
			.andExpect(jsonPath("$.startDate").value(startDate.toString()))
			.andExpect(jsonPath("$.endDate").value(endDate.toString()))
			.andExpect(jsonPath("$.pricingMode").value("WEEKLY"))
			.andExpect(jsonPath("$.amount").value(900));

		assertThat(rentalRepository.count()).isEqualTo(1);
	}

	@Test
	@DisplayName("E6: Rechazar el alquiler de un equipo inexistente responde 404")
	void rentingMissingEquipmentReturns404() throws Exception {
		LocalDate startDate = LocalDate.now();
		LocalDate endDate = startDate.plusDays(2);

		createRental(rentalRequest(99L, startDate, endDate))
			.andExpect(status().isNotFound())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.status").value(404))
			.andExpect(jsonPath("$.detail").value("No existe el equipo con id 99"));

		assertThat(rentalRepository.count()).isZero();
	}

	@Test
	@DisplayName("E7: Rechazar un alquiler con la fecha de fin anterior a la de inicio responde 400")
	void rentingWithEndDateBeforeStartDateReturns400() throws Exception {
		createEquipment()
			.andExpect(status().isCreated());
		LocalDate startDate = LocalDate.now().plusDays(2);
		LocalDate endDate = startDate.minusDays(1);

		createRental(rentalRequest(1L, startDate, endDate))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("La solicitud contiene datos inválidos"))
			.andExpect(jsonPath("$.errors.endDateValid").isNotEmpty());

		assertThat(rentalRepository.count()).isZero();
	}

	private ResultActions createEquipment() throws Exception {
		return mockMvc.perform(post("/api/v1/equipment")
			.contentType(MediaType.APPLICATION_JSON)
			.content(EQUIPMENT_REQUEST));
	}

	private ResultActions createRental(String request) throws Exception {
		return mockMvc.perform(post("/api/v1/rentals")
			.contentType(MediaType.APPLICATION_JSON)
			.content(request));
	}

	private String rentalRequest(Long equipmentId, LocalDate startDate, LocalDate endDate) {
		return """
			{
				"equipmentId": %d,
				"startDate": "%s",
				"endDate": "%s"
			}
			""".formatted(equipmentId, startDate, endDate);
	}
}
