package edu.kit.kastel.model;

/**
 * Represents the result of an operation, including its type and an optional message.
 * @author uhqxi
 */
public class Result {
    /**
     * The type of the result.
     */
    private final ResultTypes result;

    /**
     * The message associated with the result.
     */
    private final String message;

    /**
     * Constructs a Result with the specified result type and a default empty message.
     *
     * @param result the type of the result
     */
    public Result(ResultTypes result) {
        this(result, " ");
    }

    /**
     * Constructs a Result with the specified result type and message.
     *
     * @param result  the type of the result
     * @param message the message associated with the result
     */
    public Result(ResultTypes result, String message) {
        this.result = result;
        this.message = message;
    }

    /**
     * Returns the type of the result.
     *
     * @return the result type
     */
    public ResultTypes getResult() {
        return result;
    }

    /**
     * Returns the message associated with the result.
     *
     * @return the result message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Creates a Result representing a successful operation.
     *
     * @return a success Result
     */
    public static Result success() {
        return new Result(ResultTypes.SUCCESS);
    }

    /**
     * Creates a Result representing a failed operation.
     *
     * @return a failure Result
     */
    public static Result failure() {
        return new Result(ResultTypes.FAILURE);
    }

    /**
     * Returns a Result based on the boolean input.
     * If true, returns success; otherwise, returns failure.
     *
     * @param result the boolean result to decide on
     * @return success Result if true, failure Result if false
     */
    public static Result resultDecider(boolean result) {
        if (result) {
            return success();
        }
        return failure();
    }

    /**
     * Creates a Result representing a running operation.
     *
     * @return a running  Result
     */
    public static Result running() {
        return new Result(ResultTypes.RUNNING);
    }
}

