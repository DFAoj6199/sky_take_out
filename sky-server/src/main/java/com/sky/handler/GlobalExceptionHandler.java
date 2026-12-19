package com.sky.handler;

import com.sky.constant.MessageConstant;
import com.sky.exception.BaseException;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.exception.PasswordErrorException;
import com.sky.exception.SetmealEnableFailedException;
import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLIntegrityConstraintViolationException;

/**
 * 全局异常处理器，处理项目中抛出的业务异常
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 捕获业务异常
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result exceptionHandler(Exception ex){
        //log.error("真正接住异常的类型：{}", ex.getClass().getName());
        log.error("异常信息：{}", ex.getMessage());
        return Result.error(MessageConstant.UNKNOWN_ERROR);
    }

    /**
     * 重复异常
     */
    @ExceptionHandler
    public Result DuplicateException(DuplicateKeyException e) {
        String msg = e.getMessage();
        //log.error("真正接住异常的类型：{}", e.getClass().getName());
        log.error("异常信息：{}", msg);

        if (msg.contains("Duplicate entry")) {
            msg = msg.substring(msg.indexOf("Duplicate"));
            String[] split = msg.split(" ");
            String key = split[2];
            return Result.error(key + MessageConstant.ALREADY_EXISTS);
        } else {
            return Result.error(MessageConstant.UNKNOWN_ERROR);
        }

    }

    @ExceptionHandler
    public Result deleteDishException(DeletionNotAllowedException ex) {
        String e = ex.getMessage();
        log.error("异常：{}", e);
        return Result.error(e);
    }

    @ExceptionHandler
    public Result SetmealEnableFailedException(SetmealEnableFailedException e) {
        String msg = e.getMessage();
        log.info("异常信息：{}", msg);
        return Result.error(msg);
    }

    @ExceptionHandler
    public Result PasPasswordErrorExceptions(PasswordErrorException e) {
        String msg = e.getMessage();
        log.info("密码错误");
        return Result.error(msg);
    }

}
