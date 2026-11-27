package com.nelioalves.workshopmongo.resources.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

import org.junit.jupiter.api.Test;

class URLTest {

	@Test
	void decodeParamShouldDecodeEncodedSpacesAndAccents() {
		assertThat(URL.decodeParam("bom%20dia")).isEqualTo("bom dia");
		assertThat(URL.decodeParam("S%C3%A3o%20Paulo")).isEqualTo("São Paulo");
	}

	@Test
	void decodeParamShouldReturnEmptyStringOnNullOrInvalidEncoding() {
		assertThat(URL.decodeParam(null)).isEmpty();
		assertThat(URL.decodeParam("%ZZ")).isEmpty();
	}

	@Test
	void convertDateShouldParseIsoDateInGmt() throws Exception {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
		Date expected = sdf.parse("2018-03-21");

		Date result = URL.convertDate("2018-03-21", new Date(0L));

		assertThat(result).isEqualTo(expected);
	}

	@Test
	void convertDateShouldReturnDefaultValueWhenBlankOrInvalid() {
		Date fallback = new Date(0L);

		assertThat(URL.convertDate("", fallback)).isEqualTo(fallback);
		assertThat(URL.convertDate("data-invalida", fallback)).isEqualTo(fallback);
	}
}
