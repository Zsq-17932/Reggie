package com.itheima.reggie;

import com.itheima.reggie.common.CustomException;
import com.itheima.reggie.common.Result;
import com.itheima.reggie.controller.AdminEmployeeController;
import com.itheima.reggie.service.EmployeeService;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 任务 3：批量停用接口的参数校验与去重单元测试（不启动 Spring、不访问数据库）
 */
public class AdminEmployeeControllerTest {

    private final EmployeeService employeeService = mock(EmployeeService.class);
    private final AdminEmployeeController controller = new AdminEmployeeController(employeeService);

    @Test
    public void disable_deduplicatesIds_andReturnsActualCount() {
        when(employeeService.disableByIds(Arrays.asList(2L, 3L))).thenReturn(2);

        Result<Integer> result = controller.disable(Arrays.asList(2L, 3L, 2L));

        assertEquals(200, result.getCode());
        assertEquals(2, result.getData());
        verify(employeeService).disableByIds(Arrays.asList(2L, 3L));
    }

    @Test
    public void disable_rejectsMissingOrEmptyBody_withCode400() {
        CustomException missing = assertThrows(CustomException.class, () -> controller.disable(null));
        assertEquals(400, missing.getCode());

        CustomException empty = assertThrows(CustomException.class,
                () -> controller.disable(Collections.emptyList()));
        assertEquals(400, empty.getCode());
        verifyNoInteractions(employeeService);
    }

    @Test
    public void disable_rejectsNullOrNonPositiveIds_withCode400() {
        for (Long badId : Arrays.asList(null, 0L, -1L)) {
            CustomException ex = assertThrows(CustomException.class,
                    () -> controller.disable(Arrays.asList(2L, badId)));
            assertEquals(400, ex.getCode());
        }
        verifyNoInteractions(employeeService);
    }
}
