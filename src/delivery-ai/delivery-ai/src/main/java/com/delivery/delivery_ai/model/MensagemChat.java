package com.delivery.delivery_ai.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "mensagens_chat")
public class MensagemChat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Cliente é obrigatório")
    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @NotBlank(message = "Remetente é obrigatório")
    @Pattern(regexp = "^(CLIENTE|SISTEMA|IA)$", message = "Remetente deve ser: CLIENTE, SISTEMA ou IA")
    @Column(nullable = false, length = 10)
    private String remetente;

    @NotBlank(message = "Conteúdo é obrigatório")
    @Size(max = 5000, message = "Conteúdo deve ter no máximo 5000 caracteres")
    @Column(columnDefinition = "TEXT", nullable = false)
    private String conteudo;

    @Column(name = "data_hora", nullable = false, updatable = false)
    private LocalDateTime dataHora = LocalDateTime.now();

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public String getRemetente() { return remetente; }
    public void setRemetente(String remetente) { this.remetente = remetente; }
    public String getConteudo() { return conteudo; }
    public void setConteudo(String conteudo) { this.conteudo = conteudo; }
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
}