package com.campusmaster.application.services;

import com.campusmaster.application.dto.*;
import com.campusmaster.domain.entities.*;
import com.campusmaster.domain.enums.RoleType;
import com.campusmaster.domain.exceptions.AuthenticationException;
import com.campusmaster.domain.exceptions.BusinessException;
import com.campusmaster.domain.repositories.*;
import com.campusmaster.infrastructure.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service pour la gestion de l'authentification
 */
@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final AdminRepository adminRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    
    /**
     * Inscription d'un nouvel utilisateur
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Un utilisateur avec cet email existe déjà");
        }
        
        // Récupérer le rôle
        Role role = roleRepository.findByName(request.getRole())
                .orElseThrow(() -> new BusinessException("Rôle non trouvé"));
        
        // Créer l'utilisateur selon le rôle
        User user = createUserByRole(request, role);
        
        // Sauvegarder l'utilisateur
        user = saveUserByRole(user, request.getRole());
        
        // Générer les tokens
        var userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(user.getRoles().stream()
                        .map(r -> new org.springframework.security.core.authority.SimpleGrantedAuthority(r.getName().name()))
                        .collect(Collectors.toList()))
                .build();
        
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        
        // Sauvegarder le refresh token
        saveRefreshToken(user, refreshToken);
        
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpiration())
                .user(mapToUserResponse(user))
                .build();
    }
    
    /**
     * Connexion d'un utilisateur
     */
    @Transactional
    public AuthResponse login(LoginRequest request) {
        // Authentifier l'utilisateur
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (Exception e) {
            throw new AuthenticationException("Email ou mot de passe incorrect");
        }
        
        // Récupérer l'utilisateur
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AuthenticationException("Utilisateur non trouvé"));
        
        // Vérifier si le compte est activé
        if (!user.getEnabled()) {
            throw new AuthenticationException("Compte désactivé");
        }
        
        // Mettre à jour la date de dernière connexion
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
        
        // Générer les tokens
        var userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(user.getRoles().stream()
                        .map(r -> new org.springframework.security.core.authority.SimpleGrantedAuthority(r.getName().name()))
                        .collect(Collectors.toList()))
                .build();
        
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        
        // Supprimer les anciens refresh tokens et sauvegarder le nouveau
        refreshTokenRepository.deleteByUser(user);
        saveRefreshToken(user, refreshToken);
        
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpiration())
                .user(mapToUserResponse(user))
                .build();
    }
    
    /**
     * Rafraîchissement du token d'accès
     */
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new AuthenticationException("Refresh token invalide"));
        
        // Vérifier si le token est expiré ou révoqué
        if (refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new AuthenticationException("Refresh token expiré");
        }
        
        if (refreshToken.getRevoked()) {
            throw new AuthenticationException("Refresh token révoqué");
        }
        
        User user = refreshToken.getUser();
        
        // Générer un nouveau token d'accès
        var userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(user.getRoles().stream()
                        .map(r -> new org.springframework.security.core.authority.SimpleGrantedAuthority(r.getName().name()))
                        .collect(Collectors.toList()))
                .build();
        
        String newAccessToken = jwtService.generateAccessToken(userDetails);
        
        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(request.getRefreshToken())
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpiration())
                .user(mapToUserResponse(user))
                .build();
    }
    
    /**
     * Déconnexion (révocation du refresh token)
     */
    @Transactional
    public void logout(String refreshToken) {
        RefreshToken token = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new AuthenticationException("Token non trouvé"));
        
        token.setRevoked(true);
        refreshTokenRepository.save(token);
    }
    
    /**
     * Crée un utilisateur selon son rôle
     */
    private User createUserByRole(RegisterRequest request, Role role) {
        User user;
        
        switch (request.getRole()) {
            case ROLE_STUDENT -> {
                if (request.getStudentNumber() != null && 
                    studentRepository.existsByStudentNumber(request.getStudentNumber())) {
                    throw new BusinessException("Ce numéro étudiant existe déjà");
                }
                Student student = new Student();
                student.setStudentNumber(request.getStudentNumber());
                student.setDepartment(request.getDepartment());
                student.setLevel(request.getLevel());
                student.setSpecialization(request.getSpecialization());
                user = student;
            }
            case ROLE_TEACHER -> {
                Teacher teacher = new Teacher();
                teacher.setTitle(request.getTitle());
                teacher.setDepartment(request.getDepartment());
                teacher.setSpecialization(request.getSpecialization());
                teacher.setBio(request.getBio());
                user = teacher;
            }
            case ROLE_ADMIN -> {
                Admin admin = new Admin();
                admin.setPosition(request.getPosition());
                admin.setDepartment(request.getDepartment());
                user = admin;
            }
            default -> throw new BusinessException("Rôle invalide");
        }
        
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhone(request.getPhone());
        user.setEnabled(true);
        user.setAccountNonLocked(true);
        user.setRoles(Set.of(role));
        
        return user;
    }
    
    /**
     * Sauvegarde un utilisateur selon son rôle
     */
    private User saveUserByRole(User user, RoleType roleType) {
        return switch (roleType) {
            case ROLE_STUDENT -> studentRepository.save((Student) user);
            case ROLE_TEACHER -> teacherRepository.save((Teacher) user);
            case ROLE_ADMIN -> adminRepository.save((Admin) user);
        };
    }
    
    /**
     * Sauvegarde un refresh token
     */
    private void saveRefreshToken(User user, String token) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(token);
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(LocalDateTime.now().plusDays(7)); // 7 jours
        refreshToken.setRevoked(false);
        refreshTokenRepository.save(refreshToken);
    }
    
    /**
     * Convertit un User en UserResponse
     */
    private UserResponse mapToUserResponse(User user) {
        UserResponse response = UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phone(user.getPhone())
                .avatar(user.getAvatar())
                .enabled(user.getEnabled())
                .roles(user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()))
                .createdAt(user.getCreatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .build();
        
        // Ajouter les champs spécifiques selon le type
        if (user instanceof Student student) {
            response.setStudentNumber(student.getStudentNumber());
            response.setDepartment(student.getDepartment());
            response.setLevel(student.getLevel());
            response.setSpecialization(student.getSpecialization());
        } else if (user instanceof Teacher teacher) {
            response.setTitle(teacher.getTitle());
            response.setDepartment(teacher.getDepartment());
            response.setSpecialization(teacher.getSpecialization());
            response.setBio(teacher.getBio());
        } else if (user instanceof Admin admin) {
            response.setPosition(admin.getPosition());
            response.setDepartment(admin.getDepartment());
        }
        
        return response;
    }
}
