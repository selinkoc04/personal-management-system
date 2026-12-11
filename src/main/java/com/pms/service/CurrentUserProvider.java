package com.pms.service;

import java.util.Optional;

/**
 * O anki oturum sahibinin kullanıcı adını verir.
 * Servisler Spring Security'ye doğrudan bağımlı olmak yerine bu arayüze bağımlıdır;
 * testlerde kolayca mock'lanabilir.
 */
public interface CurrentUserProvider {

    Optional<String> currentUsername();

    /** Oturum yoksa (ör. uygulama açılışındaki demo veri yüklemesi) "sistem" döner. */
    default String currentUsernameOrSystem() {
        return currentUsername().orElse("sistem");
    }
}
