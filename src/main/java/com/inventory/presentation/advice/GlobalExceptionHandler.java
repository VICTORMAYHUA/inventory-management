package com.inventory.presentation.advice;

import com.inventory.domain.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Convierte las excepciones en páginas de error amigables, sin mostrar detalles técnicos al usuario.
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final String NOT_FOUND_VIEW = "error/404";
    private static final String GENERAL_ERROR_VIEW = "error/500";

    @ExceptionHandler(ResourceNotFoundException.class)
    public ModelAndView handleResourceNotFound(ResourceNotFoundException resourceNotFoundException) {
        return buildErrorPage(NOT_FOUND_VIEW, HttpStatus.NOT_FOUND, resourceNotFoundException.getMessage());
    }

    @ExceptionHandler({NoResourceFoundException.class, MethodArgumentTypeMismatchException.class})
    public ModelAndView handleInvalidAddress(Exception invalidAddressException) {
        return buildErrorPage(NOT_FOUND_VIEW, HttpStatus.NOT_FOUND, "La página solicitada no existe");
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ModelAndView handleConcurrentModification(ObjectOptimisticLockingFailureException concurrentModificationException) {
        return buildErrorPage(GENERAL_ERROR_VIEW, HttpStatus.CONFLICT,
                "Otro usuario modificó este registro al mismo tiempo. Vuelva a cargar la página e intente nuevamente.");
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleUnexpectedError(Exception unexpectedException, HttpServletRequest httpRequest) {
        log.error("Error inesperado en {}", httpRequest.getRequestURI(), unexpectedException);
        return buildErrorPage(GENERAL_ERROR_VIEW, HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error inesperado. Si el problema continúa, contacte al administrador.");
    }

    private ModelAndView buildErrorPage(String viewName, HttpStatus httpStatus, String errorMessage) {
        ModelAndView errorPage = new ModelAndView(viewName);
        errorPage.setStatus(httpStatus);
        errorPage.addObject("errorMessage", errorMessage);
        return errorPage;
    }
}
