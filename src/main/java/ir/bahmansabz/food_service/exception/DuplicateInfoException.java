package ir.bahmansabz.food_service.exception;

public class DuplicateInfoException extends RuntimeException{
    public DuplicateInfoException(){
        super("Duplicate info");
    }
}
