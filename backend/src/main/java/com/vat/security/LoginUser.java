package com.vat.security;

import java.util.List;

public record LoginUser(Long id, String username, String nickname, int dataScope, List<String> perms) {
}