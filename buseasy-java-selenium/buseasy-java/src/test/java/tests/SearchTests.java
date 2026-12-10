package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.SearchPage;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SearchTests extends BaseTest {

    private static final List<String> GROUP_A_BUSES = Arrays.asList(
            "Shyamoli", "Greenline", "Shyamoli Volvo 9600S",
            "Dream Cruiser", "Kalosona DreamLine", "Konark Cruiser");
    private static final List<String> GROUP_B_BUSES = Arrays.asList(
            "Sampark", "Galaxy", "Gulty", "Challenger", "Crown", "Winner");
    private static final Set<String> GROUP_A_DEPARTURES = new HashSet<>(
            Arrays.asList("1:20 PM", "1:40 PM", "2:00 PM", "2:20 PM", "2:30 PM"));
    private static final Set<String> GROUP_A_ARRIVALS = new HashSet<>(
            Arrays.asList("9:00 AM", "9:15 AM", "9:30 AM", "9:45 AM", "10:00 AM"));

    private SearchPage loggedInSearchPage() {
        registerNewUserAndLogin("Male");
        return new SearchPage(driver);
    }

    @Test(groups = {"regression"}, description = "TC-021: From city is fixed")
    public void tc021_fromCityIsFixed() {
        SearchPage search = loggedInSearchPage();
        Assert.assertEquals(search.getFromValue(), "Bhubaneswar");
        Assert.assertTrue(search.isFromReadOnly(), "From field should not be editable");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC-022: Destination list has exactly 7 cities")
    public void tc022_destinationList() {
        List<String> options = loggedInSearchPage().getDestinationOptions();
        Assert.assertEquals(options.size(), 8, "placeholder + 7 destinations expected: " + options);
        Set<String> destinations = new HashSet<>(options.subList(1, options.size()));
        Set<String> expected = new HashSet<>(Arrays.asList(
                "Hyderabad", "Bangalore", "Kolkata", "Rourkela", "Mumbai", "Berhampur", "Surat"));
        Assert.assertEquals(destinations, expected);
    }

    @Test(groups = {"regression"}, description = "TC-023: Bus types")
    public void tc023_busTypes() {
        Assert.assertEquals(loggedInSearchPage().getBusTypeOptions(),
                Arrays.asList("Non-AC", "AC"));
    }

    @DataProvider(name = "groupADestinations")
    public Object[][] groupADestinations() {
        return new Object[][]{{"Hyderabad"}, {"Bangalore"}, {"Kolkata"}, {"Mumbai"}, {"Surat"}};
    }

    @Test(groups = {"smoke", "sanity", "regression"}, dataProvider = "groupADestinations",
          description = "TC-024: Group A bus names")
    public void tc024_groupABusNames(String destination) {
        SearchPage search = loggedInSearchPage();
        search.search(destination, "AC");
        Assert.assertEquals(search.busNames(), GROUP_A_BUSES);
    }

    @Test(groups = {"regression"}, dataProvider = "groupADestinations",
          description = "TC-025: Group A departure and arrival times")
    public void tc025_groupATimings(String destination) {
        SearchPage search = loggedInSearchPage();
        search.search(destination, "AC");
        for (String dep : search.departures()) {
            Assert.assertTrue(GROUP_A_DEPARTURES.contains(dep), "Unexpected departure time: " + dep);
        }
        for (String arr : search.arrivals()) {
            Assert.assertTrue(GROUP_A_ARRIVALS.contains(arr), "Unexpected arrival time: " + arr);
        }
    }

    @Test(groups = {"regression"}, description = "TC-026: Group A features")
    public void tc026_groupAFeatures() {
        SearchPage search = loggedInSearchPage();
        search.search("Hyderabad", "AC");
        for (String features : search.features()) {
            Assert.assertTrue(features.contains("WiFi"), features);
            Assert.assertTrue(features.contains("Water bottle"), features);
            Assert.assertTrue(features.contains("reading light"), features);
            Assert.assertTrue(features.contains("Snacks"), features);
        }
    }

    @Test(groups = {"smoke", "regression"}, description = "TC-027: Rourkela bus names")
    public void tc027_rourkelaBusNames() {
        SearchPage search = loggedInSearchPage();
        search.search("Rourkela", "Non-AC");
        Assert.assertEquals(search.busNames(), GROUP_B_BUSES);
    }

    @Test(groups = {"regression"}, description = "TC-028: Rourkela timings and features")
    public void tc028_rourkelaTimingsAndFeatures() {
        SearchPage search = loggedInSearchPage();
        search.search("Rourkela", "AC");
        for (String dep : search.departures()) {
            Assert.assertTrue(dep.endsWith("PM") && dep.startsWith("8:") || dep.startsWith("9:"),
                    "Rourkela departure must be between 8:30 PM and 9:30 PM: " + dep);
        }
        for (String arr : search.arrivals()) {
            Assert.assertEquals(arr, "5:30 AM");
        }
        for (String features : search.features()) {
            Assert.assertTrue(features.contains("Water bottle") && features.contains("Reading light"), features);
            Assert.assertFalse(features.contains("WiFi") || features.contains("Snacks"),
                    "Rourkela buses should not list WiFi or Snacks: " + features);
        }
    }

    @Test(groups = {"regression"}, description = "TC-029: Search without destination")
    public void tc029_searchWithoutDestination() {
        SearchPage search = loggedInSearchPage();
        search.search("", "AC");
        Assert.assertTrue(search.message().contains("select destination"));
    }

    @Test(groups = {"regression"}, description = "TC-030: Berhampur (bus details pending from BA)")
    public void tc030_berhampurSearch() {
        SearchPage search = loggedInSearchPage();
        search.search("Berhampur", "Non-AC");
        Assert.assertTrue(search.message().contains("No buses available"));
    }
}
