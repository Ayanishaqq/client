
Java

package com.nebula.auth;

public interface TokenStore {
    void save(String key, String value) throws Exception;
    String load(String key) throws Exception;
    void delete(String key) throws Exception;
}
