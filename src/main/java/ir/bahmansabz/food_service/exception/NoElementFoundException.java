package ir.bahmansabz.food_service.exception;

public class NoElementFoundException extends RuntimeException{
    public NoElementFoundException(){
        super("No element found");
    }
}
