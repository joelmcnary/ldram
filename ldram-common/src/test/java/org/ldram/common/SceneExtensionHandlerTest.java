/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ldram.common.ldram.file.ActorLine;
import org.ldram.common.ldram.file.ObjectEndLine;
import org.ldram.common.ldram.file.SceneExtensionHandler;
import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.util.ExtensionsServer;

public class SceneExtensionHandlerTest {

	@Test
	public void testNameParsing() {
		// Given a String "LDRAM NAME Test"
		String commentContent = "LDRAM NAME Test";
		String[] parsedComment = new String[] { "LDRAM", "NAME", "Test" };

		// When the ScenExtensionHandler parses it
		Comment comment = new SceneExtensionHandler().parseComment(commentContent, parsedComment);

		// The the result of the parsing is an ActorLine
		Assertions.assertTrue(comment instanceof ActorLine);

		// And the name of the Actor Line is "Test"
		Assertions.assertEquals("Test", ((ActorLine) comment).getActorName());
	}

	@Test
	public void testEndParsing() {
		// Given a String "LDRAM END"
		String commentContent = "LDRAM END";
		String[] parsedComment = new String[] { "LDRAM", "END" };

		// When the ScenExtensionHandler parses it
		Comment comment = new SceneExtensionHandler().parseComment(commentContent, parsedComment);

		// The the result of the parsing is an ObjectEndLine
		Assertions.assertTrue(comment instanceof ObjectEndLine);
	}

	@Test
	public void testEntensionHandlingg() {
		// Given a Comment "LDRAM NAME Test"
		Comment comment = new Comment();
		comment.setComment("LDRAM NAME Test");

		// When the ExtensionServer parses it
		SceneExtensionHandler.register();
		LDrawFileLine ldramFileLine = ExtensionsServer.parseComment(comment);

		// The the result of the parsing is an ActorLine
		Assertions.assertTrue(ldramFileLine instanceof ActorLine);

		// And the name of the Actor Line is "Test"
		Assertions.assertEquals("Test", ((ActorLine) ldramFileLine).getActorName());
	}

}
