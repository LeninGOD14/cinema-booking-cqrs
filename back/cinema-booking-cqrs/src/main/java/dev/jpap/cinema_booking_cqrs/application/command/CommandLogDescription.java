package dev.jpap.cinema_booking_cqrs.application.command;

public record CommandLogDescription(String commandName, String generatedIdentifier, String parameters) {

	public static CommandLogDescription withoutGeneratedIdentifier(String commandName, String parameters) {
		return new CommandLogDescription(commandName, "", parameters);
	}

	public String describeCompletion() {
		return generatedIdentifier.isEmpty()
				? commandName + " " + parameters
				: commandName + " " + generatedIdentifier + " " + parameters;
	}

}
