package com.projeto_pi.Projeto.PI.service;

import com.projeto_pi.Projeto.PI.dto.ConfiguracoesDTOs.Gps;
import com.projeto_pi.Projeto.PI.dto.ConfiguracoesDTOs.GpsRequest;
import com.projeto_pi.Projeto.PI.dto.ConfiguracoesDTOs.Location;
import com.projeto_pi.Projeto.PI.dto.ConfiguracoesDTOs.Passport;
import com.projeto_pi.Projeto.PI.dto.ConfiguracoesDTOs.SearchOrigin;
import com.projeto_pi.Projeto.PI.dto.ConfiguracoesDTOs.Settings;
import com.projeto_pi.Projeto.PI.dto.ConfiguracoesDTOs.SettingsRequest;
import com.projeto_pi.Projeto.PI.entity.InvestidorMentor;
import com.projeto_pi.Projeto.PI.entity.Papel;
import com.projeto_pi.Projeto.PI.entity.PreferenciasUsuario;
import com.projeto_pi.Projeto.PI.entity.PreferenciasUsuario.Tema;
import com.projeto_pi.Projeto.PI.entity.StatusUsuario;
import com.projeto_pi.Projeto.PI.entity.Usuario;
import com.projeto_pi.Projeto.PI.matching.Formatos;
import com.projeto_pi.Projeto.PI.matching.Regioes;
import com.projeto_pi.Projeto.PI.matching.geo.FonteMunicipio;
import com.projeto_pi.Projeto.PI.matching.geo.Geolocalizacao;
import com.projeto_pi.Projeto.PI.matching.geo.Geolocalizacao.Ponto;
import com.projeto_pi.Projeto.PI.repository.PreferenciasUsuarioRepository;
import com.projeto_pi.Projeto.PI.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Página Configurações: tema, mensagens de quem não é conexão e a busca por distância.
 *
 * Ponto de partida da busca: o passaporte (cidade escolhida), se ativo; senão, o GPS compartilhado.
 * Sem nenhum dos dois não há filtro por distância (ninguém perde perfis sem ter consentido).
 * A posição de cada pessoa para os outros: o GPS, se compartilhado; senão, o centro da cidade do perfil.
 */
@Service
public class ConfiguracoesService {

    private final UsuarioRepository usuarios;
    private final PreferenciasUsuarioRepository preferencias;
    private final Geolocalizacao geo;
    private final FonteMunicipio municipios;

    public ConfiguracoesService(UsuarioRepository usuarios, PreferenciasUsuarioRepository preferencias, Geolocalizacao geo,
                                FonteMunicipio municipios) {
        this.usuarios = usuarios;
        this.preferencias = preferencias;
        this.geo = geo;
        this.municipios = municipios;
    }

    /** Preferências gravadas ou os valores padrão (sem gravar). */
    @Transactional(readOnly = true)
    public PreferenciasUsuario de(Long usuarioId) {
        return preferencias.findByUsuarioId(usuarioId).orElseGet(() -> PreferenciasUsuario.padrao(usuarioId));
    }

    /** Preferências de vários usuários de uma vez (quem não tem, fica de fora do mapa). */
    @Transactional(readOnly = true)
    public Map<Long, PreferenciasUsuario> deVarios(Collection<Long> usuarioIds) {
        Map<Long, PreferenciasUsuario> mapa = new HashMap<>();
        if (!usuarioIds.isEmpty()) {
            preferencias.findByUsuarioIdIn(usuarioIds).forEach(p -> mapa.put(p.getUsuarioId(), p));
        }
        return mapa;
    }

    /** Ponto de onde parte a busca do usuário: passaporte, se ativo; senão, GPS; senão, nenhum. */
    public Optional<Ponto> pontoDeBusca(PreferenciasUsuario p) {
        if (p.passaporteComCoordenadas()) {
            return Optional.of(new Ponto(p.getPassaporteLatitude(), p.getPassaporteLongitude()));
        }
        if (p.temGps()) {
            return Optional.of(new Ponto(p.getGpsLatitude().doubleValue(), p.getGpsLongitude().doubleValue()));
        }
        return Optional.empty();
    }

    /** Onde a pessoa está para os outros: GPS compartilhado ou o centro da cidade do perfil. */
    public Optional<Ponto> posicao(Long usuarioId, PreferenciasUsuario p, String cidade, String uf) {
        if (p != null && p.temGps()) {
            return Optional.of(new Ponto(p.getGpsLatitude().doubleValue(), p.getGpsLongitude().doubleValue()));
        }
        return geo.centroDe(cidade, uf);
    }

    /** Localização do passaporte (cidade e UF) para a afinidade por proximidade do investidor. */
    public Location localizacaoDoMatching(Usuario usuario, PreferenciasUsuario p) {
        if (p.passaporteComCoordenadas()) {
            return new Location(p.getPassaporteCidade(), p.getPassaporteUf());
        }
        return localizacaoDoPerfil(usuario);
    }

    @Transactional(readOnly = true)
    public Settings ler(String email) {
        Usuario usuario = participante(email);
        return montar(usuario, de(usuario.getId()));
    }

    @Transactional
    public Settings salvar(String email, SettingsRequest pedido) {
        Usuario usuario = participante(email);
        if (pedido == null) {
            throw erro(HttpStatus.BAD_REQUEST, "Informe as configurações");
        }
        PreferenciasUsuario p = preferencias.findByUsuarioId(usuario.getId())
                .orElseGet(() -> new PreferenciasUsuario(usuario.getId()));
        if (pedido.theme() != null) {
            try {
                p.setTema(Tema.valueOf(pedido.theme().strip().toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException e) {
                throw erro(HttpStatus.BAD_REQUEST, "Tema inválido: use CLARO ou ESCURO");
            }
        }
        if (pedido.acceptMessagesFromNonConnections() != null) {
            p.setAceitaMensagensSemConexao(pedido.acceptMessagesFromNonConnections());
        }
        if (Boolean.TRUE.equals(pedido.clearGps())) {
            p.definirGps(null, null);
        }
        if (pedido.gps() != null) {
            GpsRequest gps = pedido.gps();
            if (gps.latitude() == null || gps.longitude() == null
                    || Math.abs(gps.latitude()) > 90 || Math.abs(gps.longitude()) > 180) {
                throw erro(HttpStatus.BAD_REQUEST, "Localização inválida");
            }
            // ~1 km de precisão: suficiente para o raio e menos sensível do que a posição exata.
            p.definirGps(BigDecimal.valueOf(gps.latitude()).setScale(2, RoundingMode.HALF_UP),
                    BigDecimal.valueOf(gps.longitude()).setScale(2, RoundingMode.HALF_UP));
        }
        if (pedido.passport() != null) {
            Passport passaporte = pedido.passport();
            if (passaporte.active()) {
                String uf = passaporte.state() == null || passaporte.state().isBlank()
                        ? null : passaporte.state().strip().toUpperCase(Locale.ROOT);
                String cidade = passaporte.city() == null || passaporte.city().isBlank() ? null : passaporte.city().strip();
                if ((uf != null && !Regioes.ufValida(uf)) || (cidade != null && cidade.length() > 120)) {
                    throw erro(HttpStatus.BAD_REQUEST, "Cidade ou estado do passaporte inválido");
                }
                Ponto ponto;
                if (passaporte.latitude() != null && passaporte.longitude() != null) {
                    // Ponto escolhido no mapa (clique, marcador arrastado ou resultado da busca).
                    if (Math.abs(passaporte.latitude()) > 90 || Math.abs(passaporte.longitude()) > 180) {
                        throw erro(HttpStatus.BAD_REQUEST, "Ponto do passaporte inválido");
                    }
                    ponto = new Ponto(passaporte.latitude(), passaporte.longitude());
                    // Pin solto no mapa (sem cidade): descobre o município para mostrar o nome, não "ponto no mapa".
                    if (cidade == null || uf == null) {
                        var achado = municipios.municipioEm(ponto.latitude(), ponto.longitude());
                        if (achado.isPresent() && Regioes.ufValida(achado.get().uf())) {
                            cidade = achado.get().cidade();
                            uf = achado.get().uf();
                        }
                    }
                } else if (cidade != null && uf != null) {
                    // Só a cidade: usa o centro dela.
                    ponto = geo.centroDe(cidade, uf).orElseThrow(() -> erro(HttpStatus.SERVICE_UNAVAILABLE,
                            "Não conseguimos localizar essa cidade agora. Confira o nome ou tente de novo em instantes."));
                } else {
                    throw erro(HttpStatus.BAD_REQUEST, "Escolha no mapa o ponto do passaporte");
                }
                // Com município conhecido, o nome é sempre "Cidade - UF"; sem ele (ex.: no mar), o texto enviado.
                String rotulo = cidade != null && uf != null ? cidade + " - " + uf
                        : passaporte.label() == null || passaporte.label().isBlank() ? "Ponto escolhido no mapa"
                        : passaporte.label().strip();
                if (rotulo.length() > 160) {
                    rotulo = rotulo.substring(0, 160);
                }
                p.definirPassaporte(cidade, uf, ponto.latitude(), ponto.longitude(), rotulo);
            }
            p.setPassaporteAtivo(passaporte.active());
        }
        if (pedido.radiusKm() != null) {
            int raio = pedido.radiusKm();
            if (raio < PreferenciasUsuario.RAIO_MINIMO || raio > PreferenciasUsuario.RAIO_MAXIMO) {
                throw erro(HttpStatus.BAD_REQUEST, "O raio deve ficar entre " + PreferenciasUsuario.RAIO_MINIMO
                        + " e " + PreferenciasUsuario.RAIO_MAXIMO + " km");
            }
            p.setRaioKm(raio);
        }
        p.tocar();
        preferencias.save(p);
        return montar(usuario, p);
    }

    private Settings montar(Usuario usuario, PreferenciasUsuario p) {
        SearchOrigin origem = p.passaporteComCoordenadas()
                ? new SearchOrigin("PASSAPORTE", rotuloDoPassaporte(p))
                : p.temGps() ? new SearchOrigin("GPS", "Sua localização atual")
                : new SearchOrigin("NENHUMA", null);
        // O ponto do passaporte foi escolhido pela própria pessoa: volta para ela poder ver e ajustar no mapa.
        return new Settings(p.getTema().name(), p.isAceitaMensagensSemConexao(),
                new Passport(p.isPassaporteAtivo(), p.getPassaporteCidade(), p.getPassaporteUf(), rotuloDoPassaporte(p),
                        p.getPassaporteLatitude(), p.getPassaporteLongitude()),
                new Gps(p.temGps(), p.getGpsAtualizadoEm()), p.raioEfetivo(), origem, localizacaoDoPerfil(usuario));
    }

    private static String rotuloDoPassaporte(PreferenciasUsuario p) {
        if (p.getPassaporteRotulo() != null) {
            return p.getPassaporteRotulo();
        }
        return p.getPassaporteCidade() != null && p.getPassaporteUf() != null
                ? p.getPassaporteCidade() + " - " + p.getPassaporteUf() : null;
    }

    /** Município de um ponto do mapa (pin do passaporte); vazio no mar ou fora do Brasil. */
    @Transactional(readOnly = true)
    public Optional<FonteMunicipio.Municipio> municipioDoPonto(String email, double latitude, double longitude) {
        participante(email);
        if (Math.abs(latitude) > 90 || Math.abs(longitude) > 180) {
            throw erro(HttpStatus.BAD_REQUEST, "Ponto inválido");
        }
        return municipios.municipioEm(latitude, longitude).filter(m -> Regioes.ufValida(m.uf()));
    }

    /** Centro de um município, para a busca do mapa do passaporte (cidade ou capital do estado). */
    @Transactional(readOnly = true)
    public Ponto centroDoMunicipio(String email, String cidade, String uf) {
        participante(email);
        if (cidade == null || cidade.isBlank() || !Regioes.ufValida(uf)) {
            throw erro(HttpStatus.BAD_REQUEST, "Informe a cidade e a UF");
        }
        return geo.centroDe(cidade, uf).orElseThrow(() -> erro(HttpStatus.SERVICE_UNAVAILABLE,
                "Não conseguimos localizar essa cidade agora. Tente de novo em instantes."));
    }

    static Location localizacaoDoPerfil(Usuario usuario) {
        if (usuario.getInvestidorMentor() != null) {
            InvestidorMentor perfil = usuario.getInvestidorMentor();
            return new Location(vazioNulo(perfil.getCity()), vazioNulo(perfil.getState()));
        }
        if (usuario.getStartup() != null) {
            return new Location(vazioNulo(usuario.getStartup().getCity()), vazioNulo(usuario.getStartup().getState()));
        }
        return new Location(null, null);
    }

    private static String vazioNulo(String valor) {
        String texto = Formatos.texto(valor);
        return texto.isEmpty() ? null : texto;
    }

    private Usuario participante(String email) {
        Usuario usuario = usuarios.findByEmailIgnoreCase(email == null ? "" : email)
                .orElseThrow(() -> erro(HttpStatus.FORBIDDEN, "Acesso não permitido"));
        if (usuario.getStatus() != StatusUsuario.APROVADO
                || (usuario.getPapel() != Papel.INVESTIDOR && usuario.getPapel() != Papel.STARTUP)) {
            throw erro(HttpStatus.FORBIDDEN, "Acesso não permitido");
        }
        return usuario;
    }

    private static ResponseStatusException erro(HttpStatus status, String mensagem) {
        return new ResponseStatusException(status, mensagem);
    }
}
