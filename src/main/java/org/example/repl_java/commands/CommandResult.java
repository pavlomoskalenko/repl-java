package org.example.repl_java.commands;

public record CommandResult(int status, String successResult, String errorResult) {
    public static final int SUCCESS_STATUS = 0;
    public static final int ERROR_STATUS = 1;

    public CommandResult {
        successResult = successResult == null ? "" : successResult;
        errorResult = errorResult == null ? "" : errorResult;
    }

    public static class Builder {
        private final int status;
        private String success;
        private String error;

        public Builder(int status) {
            this.status = status;
        }

        public Builder success(String message) {
            this.success = message;
            return this;
        }

        public Builder error(String message) {
            this.error = message;
            return this;
        }

        public CommandResult build() {
            return new CommandResult(status, success, error);
        }
    }
}