package ph.com.guanzongroup.cas.fund.tbj;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import org.junit.Test;
import ph.com.guanzongroup.cas.fund.tbj.services.TBJControllers;
import ph.com.guanzongroup.cas.fund.tbj.services.TBJModels;
import ph.com.guanzongroup.cas.fund.ui.FundScreenControllers;

/** TBJ parameter factories (from cas-tbjhandler): nothing without the driver, a new object per call, one per screen. */
public class TBJFactoriesTest {

    @Test
    public void withoutTheDriverNothingIsBuilt() throws Exception {
        assertNull(new TBJControllers(null, null).TBJParameter());
        assertNull(new TBJControllers(null, null).SysTable());
        assertNull(new TBJModels(null).TBJMaster());
        assertNull(new TBJModels(null).SysColumn());
    }

    @Test
    public void eachCallGivesANewParameter() throws Exception {
        GRiderCAS loDriver = mock(GRiderCAS.class);
        when(loDriver.getBranchCode()).thenReturn("M001");
        TBJControllers lo = new TBJControllers(loDriver, null);
        assertNotNull(lo.TBJParameter());
        assertNotSame(lo.TBJParameter(), lo.TBJParameter());
    }

    @Test
    public void theScreenKeepsOneParameter() throws Exception {
        GRiderCAS loDriver = mock(GRiderCAS.class);
        when(loDriver.getBranchCode()).thenReturn("M001");
        FundScreenControllers lo = new FundScreenControllers(loDriver, null);
        assertSame(lo.TBJParameter(), lo.TBJParameter());
    }
}
