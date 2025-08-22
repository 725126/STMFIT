package org.zerock.b01.security;

public class ManagerLimitExceededException extends RuntimeException{
    public ManagerLimitExceededException(String msg) { super(msg); }
}
