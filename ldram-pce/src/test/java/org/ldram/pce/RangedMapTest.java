/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.pce;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ldram.pce.util.RangedMap;

public class RangedMapTest {

	@Test
	public void testValuesDropOutOneByOne() {
		// Given the following ranged map
		// | Start | End | Value |
		// |-------|-----|-------|
		// | 1 | 3 | OneThree |
		// | 1 | 4 | OneFour |
		// | 1 | 5 | OneFive |

		RangedMap<Long, String> map = new RangedMap<>();
		map.put(1L, 3L, "OneThree");
		map.put(1L, 4L, "OneFour");
		map.put(1L, 5L, "OneFive");

		// When the map is inspected

		// Then the values at 1 are "OneThree" "OneFour" and "OneFive"
		List<String> expected = Arrays.asList(new String[] { "OneThree", "OneFour", "OneFive" });
		List<String> actual = map.get(1L);
		assertContentsEqualInAnyOrder(expected, actual);

		// And the values at 2 are "OneThree" "OneFour" and "OneFive"
		expected = Arrays.asList(new String[] { "OneThree", "OneFour", "OneFive" });
		actual = map.get(2L);
		assertContentsEqualInAnyOrder(expected, actual);

		// And the values at 3 are "OneFour" and "OneFive"
		expected = Arrays.asList(new String[] { "OneFour", "OneFive" });
		actual = map.get(3L);
		assertContentsEqualInAnyOrder(expected, actual);

		// And the values at 4 are "OneFive"
		expected = Arrays.asList(new String[] { "OneFive" });
		actual = map.get(4L);
		assertContentsEqualInAnyOrder(expected, actual);

		// And the values at 5 are empty
		expected = Arrays.asList(new String[] {});
		actual = map.get(5L);
		assertContentsEqualInAnyOrder(expected, actual);

		// And the values at 0 are empty
		expected = Arrays.asList(new String[] {});
		actual = map.get(0L);
		assertContentsEqualInAnyOrder(expected, actual);
	}

	@Test
	public void testValueOnyExistsAtOnePoint() {
		// Given the following ranged map
		// | Start | End | Value |
		// |-------|-----|-------|
		// | 1 | 1 | OneOne |
		// | 1 | 4 | OneFour |
		// | 1 | 5 | OneFive |

		RangedMap<Long, String> map = new RangedMap<>();
		map.put(1L, 1L, "OneOne");
		map.put(1L, 4L, "OneFour");
		map.put(1L, 5L, "OneFive");

		// When the map is inspected

		// Then the values at 1 are "OneOne" "OneFour" and "OneFive"
		List<String> expected = Arrays.asList(new String[] { "OneOne", "OneFour", "OneFive" });
		List<String> actual = map.get(1L);
		assertContentsEqualInAnyOrder(expected, actual);

		// And the values at 2 are "OneFour" and "OneFive"
		expected = Arrays.asList(new String[] { "OneFour", "OneFive" });
		actual = map.get(2L);
		assertContentsEqualInAnyOrder(expected, actual);

		// And the values at 3 are "OneFour" and "OneFive"
		expected = Arrays.asList(new String[] { "OneFour", "OneFive" });
		actual = map.get(3L);
		assertContentsEqualInAnyOrder(expected, actual);

		// And the values at 4 are "OneFive"
		expected = Arrays.asList(new String[] { "OneFive" });
		actual = map.get(4L);
		assertContentsEqualInAnyOrder(expected, actual);

		// And the values at 5 are empty
		expected = Arrays.asList(new String[] {});
		actual = map.get(5L);
		assertContentsEqualInAnyOrder(expected, actual);

		// And the values at 0 are empty
		expected = Arrays.asList(new String[] {});
		actual = map.get(0L);
		assertContentsEqualInAnyOrder(expected, actual);
	}

	private void assertContentsEqualInAnyOrder(List<String> expected,
			List<String> actual) {
		if (expected == null) {
			Assertions.assertNull(actual);
			return;
		}
		Assertions.assertNotNull(actual);
		for (String eValue : expected) {
			Assertions.assertTrue(actual.contains(eValue));
		}
		for (String aValue : actual) {
			Assertions.assertTrue(expected.contains(aValue));
		}

	}
}
