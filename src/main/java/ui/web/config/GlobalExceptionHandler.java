package ui.web.config;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

// Affiche les erreurs dans une page au lieu de renvoyer du JSON
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ModelAndView handleException(Exception ex) {
        String message = ex.getMessage() != null ? ex.getMessage() : "Erreur inconnue";
        return page(message, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
    public ModelAndView handleNotFound(Exception ex) {
        return page("Page non trouvée.", HttpStatus.NOT_FOUND);
    }

    private ModelAndView page(String message, HttpStatus status) {
        return new ModelAndView("erreur", Map.of("title", "Erreur", "message", message), status);
    }
}
