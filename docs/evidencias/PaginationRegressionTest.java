import com.CLMTZ.Backend.config.UserContextHolder;
import com.CLMTZ.Backend.dto.security.session.UserContext;
import com.CLMTZ.Backend.controller.reinforcement.student.StudentHistoryController;
import com.CLMTZ.Backend.service.reinforcement.student.StudentHistoryService;
import org.junit.jupiter.api.*;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;

class PaginationRegressionTest {
    @TestFactory List<DynamicTest> pagination() {
        var tests = new ArrayList<DynamicTest>();
        for (String route : List.of("requests","sessions")) {
            for (String query : List.of("", "page=1&size=1", "page=2&size=100", "page=0", "page=-1",
                    "size=0", "size=-1", "size=101", "page=0&size=101", "page=abc", "size=abc",
                    "page=3&size=15&"+(route.equals("requests")?"periodId=5&statusId=2":"onlyAttended=true"))) {
                tests.add(DynamicTest.dynamicTest(route+"?"+query, () -> check(route,query)));
            }
        }
        return tests;
    }
    void check(String route,String query) throws Exception {
        var service = mock(StudentHistoryService.class);
        var mvc = MockMvcBuilders.standaloneSetup(new StudentHistoryController(service)).build();
        var user = new UserContext();
        user.setUserId(42);
        UserContextHolder.setContext(user);
        try {
            var res = mvc.perform(get("/api/student/history/"+route+(query.isEmpty()?"":"?"+query))).andReturn().getResponse();
            boolean page = query.startsWith("page=0") || query.startsWith("page=-");
            boolean size = query.startsWith("size=") && !query.contains("abc");
            boolean invalid = page || size || query.contains("abc");
            System.out.println("CASE "+route+"?"+query+" -> "+res.getStatus());
            assertEquals(invalid?400:200,res.getStatus());
            if (invalid) {
                verifyNoInteractions(service);
                if (page || size) assertTrue(res.getContentAsString(java.nio.charset.StandardCharsets.UTF_8).contains(
                    page?"La página debe ser mayor o igual a 1":"El tamaño debe estar entre 1 y 100"));
            } else {
                boolean filtered = query.startsWith("page=3");
                int p = filtered?3:query.startsWith("page=2")?2:1;
                int s = filtered?15:p==2?100:query.isEmpty()?10:1;
                if(route.equals("requests")) verify(service).getRequestHistory(42,filtered?5:null,p,s,filtered?2:null);
                else verify(service).getPreviousSessions(42,p,s,filtered);
                verifyNoMoreInteractions(service);
            }
        } finally { UserContextHolder.clear(); }
    }
}
