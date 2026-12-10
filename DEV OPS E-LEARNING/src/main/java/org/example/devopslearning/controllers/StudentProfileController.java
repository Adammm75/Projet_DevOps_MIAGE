package org.example.devopslearning.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.devopslearning.dto.PasswordChangeRequest;
import org.example.devopslearning.dto.ProfileUpdateRequest;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.services.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Profil étudiant : informations personnelles et mot de passe.
 */
@Controller
@RequestMapping("/student/profile")
@RequiredArgsConstructor
public class StudentProfileController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    // ========================================
    // VOIR LE PROFIL
    // ========================================

    /**
     * Afficher le profil de l'étudiant
     */
    @GetMapping
    public String viewProfile(Authentication auth, Model model) {
        User student = userService.findByEmail(auth.getName());

        model.addAttribute("user", student);

        // Pré-remplir le formulaire avec les informations actuelles
        ProfileUpdateRequest profileForm = new ProfileUpdateRequest();
        profileForm.setFirstName(student.getFirstName());
        profileForm.setLastName(student.getLastName());
        profileForm.setPhone(student.getPhone());
        model.addAttribute("profileForm", profileForm);
        model.addAttribute("passwordForm", new PasswordChangeRequest());

        return "profile/student-profile";
    }

    // ========================================
    // MODIFIER LES INFORMATIONS
    // ========================================

    /**
     * Mettre à jour les informations personnelles
     */
    @PostMapping("/update")
    public String updateProfile(@ModelAttribute @Valid ProfileUpdateRequest form,
                                BindingResult result,
                                Authentication auth,
                                RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", "Veuillez corriger les erreurs");
            return "redirect:/student/profile";
        }

        try {
            User student = userService.findByEmail(auth.getName());

            // Mettre à jour les informations
            student.setFirstName(form.getFirstName());
            student.setLastName(form.getLastName());

            // Un champ vide efface le numéro (il était auparavant impossible de le supprimer)
            String phone = form.getPhone() != null ? form.getPhone().trim() : "";
            student.setPhone(phone.isEmpty() ? null : phone);

            userService.updateUser(student);

            ra.addFlashAttribute("success", "Profil mis à jour avec succès !");
            return "redirect:/student/profile";

        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erreur : " + e.getMessage());
            return "redirect:/student/profile";
        }
    }

    // ========================================
    // CHANGER LE MOT DE PASSE
    // ========================================

    /**
     * Changer le mot de passe
     */
    @PostMapping("/change-password")
    public String changePassword(@ModelAttribute @Valid PasswordChangeRequest form,
                                 BindingResult result,
                                 Authentication auth,
                                 RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("errorPassword", "Veuillez corriger les erreurs");
            return "redirect:/student/profile";
        }

        try {
            User student = userService.findByEmail(auth.getName());

            // Vérifier l'ancien mot de passe
            if (!passwordEncoder.matches(form.getCurrentPassword(), student.getPassword())) {
                ra.addFlashAttribute("errorPassword", "Mot de passe actuel incorrect");
                return "redirect:/student/profile";
            }

            // Vérifier que les nouveaux mots de passe correspondent
            if (!form.getNewPassword().equals(form.getConfirmPassword())) {
                ra.addFlashAttribute("errorPassword", "Les nouveaux mots de passe ne correspondent pas");
                return "redirect:/student/profile";
            }

            // Vérifier la force du mot de passe (min 6 caractères)
            if (form.getNewPassword().length() < 6) {
                ra.addFlashAttribute("errorPassword", "Le mot de passe doit contenir au moins 6 caractères");
                return "redirect:/student/profile";
            }

            // Mettre à jour le mot de passe
            userService.changePassword(student.getId(), form.getNewPassword());

            ra.addFlashAttribute("successPassword", "Mot de passe modifié avec succès !");
            return "redirect:/student/profile";

        } catch (Exception e) {
            ra.addFlashAttribute("errorPassword", "Erreur : " + e.getMessage());
            return "redirect:/student/profile";
        }
    }

}