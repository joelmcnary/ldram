/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.finalizer;

import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.LoggerFactory;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

public class LoggerExtension implements BeforeEachCallback, AfterEachCallback {

	private final ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
	private final Logger logger = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);

	@Override
	public void beforeEach(ExtensionContext context) {
		logger.addAppender(listAppender);
		listAppender.start();
	}

	@Override
	public void afterEach(ExtensionContext context) {
		listAppender.stop();
		listAppender.list.clear();
		logger.detachAppender(listAppender);
	}

	public List<String> getMessages() {
		return listAppender.list.stream().map(ILoggingEvent::getMessage).collect(Collectors.toList());
	}

	public List<String> getFormattedMessages() {
		return listAppender.list.stream().map(ILoggingEvent::getFormattedMessage).collect(Collectors.toList());
	}

	public boolean containsMessageContaining(String... messageFragments) {
		for (String message : this.getFormattedMessages()) {
			if (this.messageContainsAllFragments(message, messageFragments)) {
				return true;
			}
		}
		return false;
	}

	private boolean messageContainsAllFragments(String message, String[] messageFragments) {
		for (String fragment : messageFragments) {
			if (!message.contains(fragment)) {
				return false;
			}
		}
		return true;
	}

}
