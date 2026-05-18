package io.codecrafters.terminal.command;

public record CommandResult(int status, String successResult, String errorResult) {
    public static final int SUCCESS_STATUS = 0;
    public static final int ERROR_STATUS = 1;

    public CommandResult {
        successResult = successResult == null ? "" : successResult;
        errorResult = errorResult == null ? "" : errorResult;
    }
}