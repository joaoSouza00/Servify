package com.servify.review;

import com.servify.shared.exception.BusinessException;
import org.springframework.http.HttpStatus;

/** RN14 */
public class AlreadyReviewedException extends BusinessException {

    public AlreadyReviewedException() {
        super(HttpStatus.CONFLICT, "Avaliação já existe",
                "Você já avaliou este profissional. Edite a sua avaliação para mudar a nota.");
    }
}
