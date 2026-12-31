package com.skillbridge.backend;

import com.skillbridge.backend.config.OpportunityAssistant;
import com.skillbridge.backend.config.OpportunityCatalog;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class OpportunityAssistantTests {
    @Test void catalogueCoversBranchesAndOfficialRoutes() {
        var routes=OpportunityCatalog.ROUTES;
        assertEquals(routes.size(),routes.stream().map(OpportunityCatalog.Route::id).distinct().count());
        for (String branch:List.of("ECE","Mechanical","EEE"))
            assertTrue(routes.stream().filter(r->r.branch().equals(branch)).count()>=5);
        assertTrue(routes.stream().anyMatch(r->r.title().contains("Group I")));
        assertTrue(routes.stream().allMatch(r->r.url().startsWith("https://")));
    }
    @Test void retrievesRelevantRoutesAndExplainsLimits() {
        var ece=OpportunityAssistant.reply("Suggest ECE roles",List.of(),false);
        assertFalse(ece.suggestions().isEmpty());
        assertTrue(ece.suggestions().stream().allMatch(r->r.branch().equals("ECE")));
        var railway=OpportunityAssistant.reply("Explain RRB options",List.of("PLC"),true);
        assertTrue(railway.suggestions().stream().allMatch(r->r.title().contains("Railway")));
        assertEquals(3,OpportunityAssistant.reply("Find Group I routes",List.of(),false).suggestions().size());
        assertTrue(OpportunityAssistant.reply("How do I improve my resume?",List.of(),false).suggestions().isEmpty());
    }
}
