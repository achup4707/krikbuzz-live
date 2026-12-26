
package com.krikbuzz.backend.dto;

public record LiveTeamScore(

        String teamId,
        String teamName,
        String shortName,
        String flagCode,
        String primaryColor,
        String secondaryColor,

        Integer inningsNumber,
        Integer runs,
        Integer wickets,
        Integer balls,
        String overs,
        Double runRate,

        boolean batting,
        String inningsStatus

) {
}
