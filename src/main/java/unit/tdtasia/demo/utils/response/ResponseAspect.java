package unit.tdtasia.demo.utils.response;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import unit.tdtasia.demo.utils.ApiErrorCode;

@Slf4j
@Aspect
@Component
public class ResponseAspect {
    @Around("@annotation(apiResponseWrapper)")
    public Object wrapResponse(ProceedingJoinPoint joinPoint, ApiResponseWrapper apiResponseWrapper) throws Throwable{
        Object result = joinPoint.proceed();
        if(result instanceof ApiResponse<?>){
            return result;
        }
        ApiErrorCode code = apiResponseWrapper.code();

        return new ApiResponse<>(code, apiResponseWrapper.value(), result);
    }

}
