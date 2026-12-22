package fr.univ.fabron.fnaf_fabron.game;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.fasterxml.jackson.annotation.JsonInclude;

import fr.univ.fabron.fnaf_fabron.game.NightRecorder.Progress;

/** Tout ce que le navigateur a besoin d'afficher. Les champs vides ne sont pas envoyés. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record StateResponse(
        GameState.Status status,
        int nightLevel,
        int currentHour,
        double temperature,
        boolean serverDoorOpen,
        boolean blackout,
        boolean leftDoorClosed,
        boolean rightDoorClosed,
        boolean windowClosed,
        Map<String, String> positions,
        List<String> events,
        String jumpscareAnimatronic,
        Progress progress) {

    static StateResponse of(GameEngineService.Snapshot snapshot) {
        GameState state = snapshot.state();
        PowerRoom power = state.getPowerRoom();
        Map<String, String> positions = new TreeMap<>();
        state.getAnimatronics().forEach((name, animatronic) -> positions.put(name, animatronic.getCurrentLocation()));
        return new StateResponse(
                state.getStatus(),
                state.getNightLevel(),
                state.currentHour(),
                power.getTemperature(),
                power.isDoorOpen(),
                power.isBlackout(),
                state.isLeftDoorClosed(),
                state.isRightDoorClosed(),
                state.isWindowClosed(),
                positions,
                state.consumeEvents(),
                state.getJumpscareAnimatronic(),
                snapshot.progress());
    }
}
