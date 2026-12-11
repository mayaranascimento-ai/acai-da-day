package projeto.acaidaday.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.*;
import java.util.Map;

@RestController
@RequestMapping("/api/loja")
public class LojaStatusController {

    // null = automático pelo horário | true = forçado aberto | false = forçado fechado
    private static Boolean overrideManual = null;

    @GetMapping("/status")
    public Map<String, Object> getStatus() {
        ZonedDateTime agora = ZonedDateTime.now(ZoneId.of("America/Fortaleza"));
        DayOfWeek dia = agora.getDayOfWeek();
        LocalTime hora = agora.toLocalTime();

        LocalTime inicioIntervalo = LocalTime.of(17, 0);
        LocalTime fimIntervalo = LocalTime.of(19, 0);

        boolean abertoHorario = false;
        boolean emIntervalo = false;
        String textoHorario;

        if (dia == DayOfWeek.TUESDAY) {
            abertoHorario = false;
            textoHorario = "Folga às terças • Abrimos amanhã às 13:00";
        } else if (dia == DayOfWeek.FRIDAY || dia == DayOfWeek.SATURDAY || dia == DayOfWeek.SUNDAY) {
            LocalTime abre = LocalTime.of(13, 0);
            LocalTime fecha = LocalTime.of(23, 0);
            abertoHorario = !hora.isBefore(abre) && !hora.isAfter(fecha);

            if (abertoHorario && !hora.isBefore(inicioIntervalo) && hora.isBefore(fimIntervalo)) {
                emIntervalo = true;
                textoHorario = "Intervalo (17h–19h) • Pedidos liberados • Entregas às 19:00";
            } else if (abertoHorario) {
                textoHorario = "Aberto até 23:00 • Entrega em 30-45 min";
            } else {
                textoHorario = "Horário Sex-Dom: 13:00 às 23:00 (Intervalo 17h–19h)";
            }
        } else {
            // Segunda, Quarta e Quinta
            LocalTime abre = LocalTime.of(13, 0);
            LocalTime fecha = LocalTime.of(22, 30);
            abertoHorario = !hora.isBefore(abre) && !hora.isAfter(fecha);

            if (abertoHorario && !hora.isBefore(inicioIntervalo) && hora.isBefore(fimIntervalo)) {
                emIntervalo = true;
                textoHorario = "Intervalo (17h–19h) • Pedidos liberados • Entregas às 19:00";
            } else if (abertoHorario) {
                textoHorario = "Aberto até 22:30 • Entrega em 30-45 min";
            } else {
                textoHorario = "Horário Seg, Qua e Qui: 13:00 às 22:30 (Intervalo 17h–19h)";
            }
        }

        boolean abertoFinal = (overrideManual != null) ? overrideManual : abertoHorario;
        boolean intervaloFinal = (overrideManual == null) && emIntervalo;
        String mensagemFinal = textoHorario;

        if (overrideManual != null) {
            mensagemFinal = overrideManual
                    ? "Aberto agora (Modo Manual) • Entrega em 30-45 min"
                    : "Fechado temporariamente pelo atendimento";
        }

        return Map.of(
                "aberto", abertoFinal,
                "intervalo", intervaloFinal,
                "mensagem", mensagemFinal,
                "modoManual", overrideManual != null
        );
    }

    @PostMapping("/alternar")
    @PreAuthorize("hasAnyRole('ADMIN', 'ATENDENTE')")
    public Map<String, Object> alternarStatus(@RequestParam String modo) {
        if ("abrir".equalsIgnoreCase(modo)) {
            overrideManual = true;
        } else if ("fechar".equalsIgnoreCase(modo)) {
            overrideManual = false;
        } else {
            overrideManual = null;
        }
        return getStatus();
    }
}