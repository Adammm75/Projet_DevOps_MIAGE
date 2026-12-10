package org.example.devopslearning.services;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.repositories.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Renvoie directement l'entité {@link org.example.devopslearning.entities.User}
     * (elle implémente UserDetails) afin que {@code @AuthenticationPrincipal User}
     * fonctionne dans les contrôleurs et que le layout puisse afficher le nom complet.
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé : " + email));
    }
}
