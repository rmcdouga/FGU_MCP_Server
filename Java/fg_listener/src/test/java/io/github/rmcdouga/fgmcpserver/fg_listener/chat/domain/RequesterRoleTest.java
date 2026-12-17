package io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class RequesterRoleTest {

	@ParameterizedTest
	@EnumSource
	void testAsString(RequesterRole role) {
		String expected = role.name().toLowerCase();
		assertEquals(expected, role.asString());
	}	

	@ParameterizedTest
	@EnumSource
	void testFromString(RequesterRole role) {
		String roleString = role.toString();
		assertEquals(role, RequesterRole.from(roleString));
		assertEquals(role, RequesterRole.from(roleString.toLowerCase()));
		assertEquals(role, RequesterRole.from(roleString.toUpperCase()));
	}

}
