package ph.com.guanzongroup.cas.fund.services;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.LogWrapper;
import org.junit.Test;

public class FundControllersTest {

    @Test
    public void journalAndPayableAreNewOnEachCall() throws Exception {
        GRiderCAS loDriver = mock(GRiderCAS.class);
        when(loDriver.getBranchCode()).thenReturn("M001");
        FundControllers loControllers = new FundControllers(loDriver, null);
        assertNotNull(loControllers.Journal());
        assertNotSame(loControllers.Journal(), loControllers.Journal());
        assertNotNull(loControllers.CachePayable());
        assertNotSame(loControllers.CachePayable(), loControllers.CachePayable());
    }

    @Test
    public void withoutTheDriverTheyAreNullAndLogged() throws Exception {
        LogWrapper loLog = mock(LogWrapper.class);
        FundControllers loControllers = new FundControllers(null, loLog);
        assertNull(loControllers.Journal());
        assertNull(loControllers.CachePayable());
        verify(loLog).severe(contains("FundControllers.Journal:"));
        verify(loLog).severe(contains("FundControllers.CachePayable:"));
        assertNull(new FundControllers(null, null).Journal());
    }
}
