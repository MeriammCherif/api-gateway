package esprit.canditature.exception;

import feign.FeignException;
import feign.codec.DecodeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduit les echecs des appels Feign en codes HTTP clairs.
 * Spring choisit le gestionnaire le plus specifique : NotFound et DecodeException
 * passent avant FeignException.
 */
@RestControllerAdvice
public class RemoteErrorHandler {

    @ExceptionHandler(FeignException.NotFound.class)
    public ProblemDetail notFound(FeignException.NotFound ex) {
        String url = ex.request() != null ? ex.request().url() : "?";
        return GlobalExceptionHandler.problem(HttpStatus.NOT_FOUND, "Remote resource not found",
                "Ressource distante introuvable : " + url);
    }

    @ExceptionHandler(DecodeException.class)
    public ProblemDetail badGateway(DecodeException ex) {
        return GlobalExceptionHandler.problem(HttpStatus.BAD_GATEWAY, "Bad gateway",
                "Reponse illisible du service distant");
    }

    // le plus general : service arrete (RetryableException), absent d'Eureka, 5xx distant...
    @ExceptionHandler(FeignException.class)
    public ProblemDetail unavailable(FeignException ex) {
        return GlobalExceptionHandler.problem(HttpStatus.SERVICE_UNAVAILABLE, "Service unavailable",
                "Service distant indisponible");
    }
}
