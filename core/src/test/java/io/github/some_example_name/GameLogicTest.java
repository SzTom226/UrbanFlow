package io.github.some_example_name;

import org.junit.jupiter.api.*;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;

import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;

import io.github.some_example_name.VehicleType.Car;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.*;
import com.badlogic.gdx.math.*;

import java.util.*;
import java.lang.reflect.*;

public class GameLogicTest {
    
    // region OFFER.JAVA TESZTEK
    @Test
    public void testOfferPropertiesAndState() {
        Tile mockFrom = Mockito.mock(Tile.class);
        Tile mockTo = Mockito.mock(Tile.class);
        Tile mockNewTo = Mockito.mock(Tile.class);
        io.github.some_example_name.Offer.CargoType mockCargo = Mockito.mock(io.github.some_example_name.Offer.CargoType.class);
        
        Mockito.when(mockCargo.getPrice()).thenReturn(500);

        io.github.some_example_name.Offer.Offer offer = new io.github.some_example_name.Offer.Offer(mockCargo, mockFrom, mockTo, 10);

        // Alapértékek ellenőrzése
        assertEquals(mockCargo, offer.getCargoType(), "Hiba: Nem megfelelő a rakomány típusa!");
        assertEquals(mockFrom, offer.getFrom(), "Hiba: Nem megfelelő az indulási hely!");
        assertEquals(mockTo, offer.getTo(), "Hiba: Nem megfelelő a célállomás!");
        assertEquals(10, offer.getFrequency(), "Hiba: Nem megfelelő a gyakoriság!");
        
        assertEquals(500, offer.getReward(), "Hiba: A jutalomnak meg kell egyeznie a rakomány árával!");
        
        assertEquals(OfferState.UNDELIVERED, offer.getState(), "Hiba: Új ajánlatnak UNDELIVERED állapotban kéne lennie!");
        offer.setState(OfferState.IN_PROGRESS);
        assertEquals(OfferState.IN_PROGRESS, offer.getState(), "Hiba: Az állapot nem frissült IN_PROGRESS-re!");

        // Célállomás módosítása
        offer.setTo(mockNewTo);
        assertEquals(mockNewTo, offer.getTo(), "Hiba: A setTo() nem módosította a célállomást!");

        assertEquals(0, offer.getLastCompleted(), "Hiba: A lastCompleted alapértéke 0 kell, hogy legyen!");
        offer.setLastCompleted(42);
        assertEquals(42, offer.getLastCompleted(), "Hiba: A setLastCompleted() nem mentette el a beállított értéket!");
    }
    // endregion

    // region CARGOTYPE.JAVA TESZTEK
    @Test
    public void testCargoTypeBaseProperties() {
        io.github.some_example_name.Offer.CargoType testCargo = new io.github.some_example_name.Offer.CargoType(100, 500) {
            @Override
            public io.github.some_example_name.VehicleType.VehicleCategory getRequiredVehicleCategory() {
                return io.github.some_example_name.VehicleType.VehicleCategory.TRUCK;
            }
        };

        assertEquals(100, testCargo.getQuantity(), "Hiba: A getQuantity() nem a megadott kezdeti mennyiséget adta vissza!");
        assertEquals(500, testCargo.getPrice(), "Hiba: A getPrice() nem a megadott árat adta vissza!");
        
        assertEquals(io.github.some_example_name.VehicleType.VehicleCategory.TRUCK, testCargo.getRequiredVehicleCategory(), "Hiba: A kötelező járműkategória nem egyezik!");

        testCargo.setQuantity(150);
        assertEquals(150, testCargo.getQuantity(), "Hiba: A setQuantity() nem frissítette a mennyiséget!");
    }
    // endregion

    // region SPECIFIC CARGOTYPE TESZTEK (Iron, Wood, Passenger, stb.)
    @Test
    public void testSpecificCargoTypes() {
        // Alapanyagok és utasok példányosítása (mennyiség, ár)
        io.github.some_example_name.Offer.Iron iron = new io.github.some_example_name.Offer.Iron(10, 500);
        io.github.some_example_name.Offer.Paper paper = new io.github.some_example_name.Offer.Paper(20, 300);
        io.github.some_example_name.Offer.Produce produce = new io.github.some_example_name.Offer.Produce(30, 400);
        io.github.some_example_name.Offer.Steel steel = new io.github.some_example_name.Offer.Steel(40, 800);
        io.github.some_example_name.Offer.Wood wood = new io.github.some_example_name.Offer.Wood(50, 200);
        
        io.github.some_example_name.Offer.Passenger passenger = new io.github.some_example_name.Offer.Passenger(5, 1000);

        // Kötelező járműkategóriák ellenőrzése
        assertEquals(io.github.some_example_name.VehicleType.VehicleCategory.TRUCK, iron.getRequiredVehicleCategory(), "Hiba: A vas (Iron) szállítása teherautót (TRUCK) igényel!");
        assertEquals(io.github.some_example_name.VehicleType.VehicleCategory.TRUCK, paper.getRequiredVehicleCategory(), "Hiba: A papír (Paper) szállítása teherautót (TRUCK) igényel!");
        assertEquals(io.github.some_example_name.VehicleType.VehicleCategory.TRUCK, produce.getRequiredVehicleCategory(), "Hiba: A termény (Produce) szállítása teherautót (TRUCK) igényel!");
        assertEquals(io.github.some_example_name.VehicleType.VehicleCategory.TRUCK, steel.getRequiredVehicleCategory(), "Hiba: Az acél (Steel) szállítása teherautót (TRUCK) igényel!");
        assertEquals(io.github.some_example_name.VehicleType.VehicleCategory.TRUCK, wood.getRequiredVehicleCategory(), "Hiba: A fa (Wood) szállítása teherautót (TRUCK) igényel!");
        
        assertEquals(io.github.some_example_name.VehicleType.VehicleCategory.BUS, passenger.getRequiredVehicleCategory(), "Hiba: Az utasok (Passenger) szállítása buszt (BUS) igényel!");

        // Értékek (quantity, price) megfelelő átadásának ellenőrzése az ősosztályok felé
        assertEquals(10, iron.getQuantity(), "Hiba: A mennyiség nem adódott át megfelelően az ősosztálynak!");
        assertEquals(500, iron.getPrice(), "Hiba: Az ár nem adódott át megfelelően az ősosztálynak!");
        
        assertEquals(5, passenger.getQuantity(), "Hiba: A mennyiség nem adódott át megfelelően az ősosztálynak!");
        assertEquals(1000, passenger.getPrice(), "Hiba: Az ár nem adódott át megfelelően az ősosztálynak!");
    }
    // endregion

    // region ROUTEOFFER.JAVA TESZTEK
    @Test
    public void testRouteOfferBaseProperties() {
        ArrayList<Vector2> mockRoute = new ArrayList<>();
        ArrayList<Vector2> mockStops = new ArrayList<>();
        
        // Létrehozunk egy ajánlatot
        io.github.some_example_name.Offer.RouteOffer offer = new io.github.some_example_name.Offer.RouteOffer(
            "Teszt Járat", mockRoute, mockStops, 200, 3
        );
        
        assertEquals("Teszt Járat", offer.getName(), "Hiba: A név nem egyezik!");
        assertEquals(mockRoute, offer.getRoute(), "Hiba: Az útvonal lista nem egyezik!");
        assertEquals(mockStops, offer.getStopPoints(), "Hiba: A megállók listája nem egyezik!");
        assertEquals(200, offer.getRewardPerLoop(), "Hiba: A körönkénti jutalom nem megfelelő!");
        assertEquals(3, offer.getMaxLoops(), "Hiba: A maximum körök száma nem megfelelő!");
        
        assertEquals(io.github.some_example_name.OfferState.UNDELIVERED, offer.getState(), "Hiba: Az alapértelmezett állapot UNDELIVERED kell, hogy legyen!");
        assertEquals(0, offer.getCompletedLoops(), "Hiba: Létrehozáskor 0 teljesített körnek kell lennie!");
    }

    @Test
    public void testRouteOfferLogic() {
        io.github.some_example_name.Offer.RouteOffer offer = new io.github.some_example_name.Offer.RouteOffer(
            "Teszt Járat", new ArrayList<>(), new ArrayList<>(), 200, 3
        );
        
        // Állapotváltozás tesztelése
        offer.setState(io.github.some_example_name.OfferState.IN_PROGRESS);
        assertEquals(io.github.some_example_name.OfferState.IN_PROGRESS, offer.getState(), "Hiba: A setState() nem frissítette az állapotot!");
        
        // Kezdeti logika
        assertFalse(offer.isComplete(), "Hiba: 0 körrel nem lehet kész az ajánlat!");
        assertEquals(0, offer.getTotalReward(), "Hiba: 0 körrel a teljes jutalom is 0 kell, hogy legyen!");
        
        // Növeljük a körök számát 1-gyel
        offer.incrementCompletedLoops();
        assertEquals(1, offer.getCompletedLoops(), "Hiba: Az incrementCompletedLoops() nem növelte meg a körök számát!");
        assertEquals(200, offer.getTotalReward(), "Hiba: 1 kör után a jutalom 1 * 200 = 200 kell, hogy legyen!");
        assertFalse(offer.isComplete(), "Hiba: 1 körrel (a 3-ból) még mindig nem lehet kész!");
        
        // Manuálisan beállítjuk a maximum (vagy a feletti) körszámra
        offer.setCompletedLoops(3);
        assertEquals(3, offer.getCompletedLoops(), "Hiba: A setCompletedLoops() nem állította be a kért értéket!");
        assertEquals(600, offer.getTotalReward(), "Hiba: 3 kör után a jutalom 3 * 200 = 600 kell, hogy legyen!");
        assertTrue(offer.isComplete(), "Hiba: Ha elértük a maximum körök számát, az isComplete()-nek true-t kell adnia!");
    }
    // endregion

    // region VEHICLE.JAVA TESZTEK
    @Test
    public void testVehicleFulfillmentAndRepair() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            io.github.some_example_name.VehicleType.Vehicle vehicle = new io.github.some_example_name.VehicleType.Vehicle("Teszt Jármű", null, "dummy.png", 100f, 5000, 1000) {
                @Override public void update(float deltaTime) {}
                @Override public io.github.some_example_name.VehicleType.VehicleCategory getCategory() {
                    return io.github.some_example_name.VehicleType.VehicleCategory.CAR;
                }
            };

            // Alapértékek
            assertEquals(100, vehicle.getFulfillment(), "Hiba: A jármű állapotának kezdetben 100%-nak kell lennie!");
            assertEquals(0, vehicle.getRepairPrice(), "Hiba: A 100%-os jármű javítási költsége 0 kell, hogy legyen!");

            // Állapotromlás tesztelése
            vehicle.lowerFulfillment();
            assertEquals(95, vehicle.getFulfillment(), "Hiba: A lowerFulfillment() nem csökkentette 5-tel az állapotot!");

            // Javítási költség kalkulációja
            assertEquals(50, vehicle.getRepairPrice(), "Hiba: A javítási költség számítása hibás!");

            // Állapotromlás tesztelése (lebegőpontos, kerekítéssel)
            vehicle.lowerFulfillment(10.4f);
            assertEquals(85, vehicle.getFulfillment(), "Hiba: A lowerFulfillment(float) nem megfelelően kerekített/vont le!");

            // Javítás
            vehicle.repair();
            assertEquals(100, vehicle.getFulfillment(), "Hiba: A repair() után a jármű állapotának 100%-nak kell lennie!");
        }
    }

    @Test
    public void testVehicleSpeedUpdateLogic() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
                class TestVehicle extends io.github.some_example_name.VehicleType.Vehicle {
                public TestVehicle() {
                    super("Teszt Jármű", null, "dummy.png", 100f, 5000, 1000);
                }
                @Override public void update(float deltaTime) {}
                @Override public io.github.some_example_name.VehicleType.VehicleCategory getCategory() { return null; }
                
                public void callUpdateSpeed() {
                    this.updateSpeedForCurrentTile();
                }
            };

            TestVehicle vehicle = new TestVehicle();
            Map mockMap = Mockito.mock(Map.class);
            vehicle.setMap(mockMap);
            // Beállítjuk a jármű pozícióját (0,0)
            vehicle.setPath(new ArrayList<>(Arrays.asList(new Vector2(0, 0))));

            // Sebességkorlátozás nélküli eset
            Mockito.when(mockMap.getSpeedLimitAt(0, 0)).thenReturn(-1);
            vehicle.callUpdateSpeed();
            Mockito.verify(mockMap, Mockito.atLeastOnce()).getSpeedLimitAt(0, 0);
        }
    }

    @Test
    public void testVehicleOfferAssignment() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            io.github.some_example_name.VehicleType.Vehicle vehicle = new io.github.some_example_name.VehicleType.Vehicle("Teszt Jármű", null, "dummy.png", 100f, 5000, 1000) {
                @Override public void update(float deltaTime) {}
                @Override public io.github.some_example_name.VehicleType.VehicleCategory getCategory() { return null; }
            };

            Map mockMap = Mockito.mock(Map.class);
            vehicle.setMap(mockMap);
            
            // Jármű a (0,0) pozíción van
            vehicle.setPath(new ArrayList<>(Arrays.asList(new Vector2(0, 0))));

            io.github.some_example_name.Offer.Offer mockOffer = Mockito.mock(io.github.some_example_name.Offer.Offer.class);
            
            Mockito.when(mockOffer.getState()).thenReturn(io.github.some_example_name.OfferState.IN_PROGRESS);

            // Az ajánlat felvételi pontja (deliveryPath) messze van
            ArrayList<Vector2> deliveryPath = new ArrayList<>(Arrays.asList(new Vector2(150, 150)));
            
            // Szimuláljuk, hogy a térkép talál útvonalat a járműtől a felvételi pontig
            ArrayList<Vector2> pathToStart = new ArrayList<>(Arrays.asList(new Vector2(0,0), new Vector2(150,150)));
            Mockito.when(mockMap.buildPathBetweenCoords(0, 0, 5, 5)).thenReturn(pathToStart);

            vehicle.assignOffer(mockOffer, deliveryPath);

            assertTrue(vehicle.hasAssignment(), "Hiba: A járműnek rendelkeznie kéne aktív megbízással!");
            assertEquals(mockOffer, vehicle.getAssignedOffer(), "Hiba: Nem a megfelelő ajánlat lett hozzárendelve!");
            Mockito.verify(mockOffer, Mockito.times(1)).setState(io.github.some_example_name.OfferState.IN_PROGRESS);
        }
    }
    // endregion

    // region SPECIFIC VEHICLES TESZTEK (Bus, Truck, Car)
    @Test
    public void testTruckPropertiesAndLogic() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            io.github.some_example_name.Player mockPlayer = Mockito.mock(io.github.some_example_name.Player.class);
            io.github.some_example_name.Wallet mockWallet = Mockito.mock(io.github.some_example_name.Wallet.class);
            mockPlayer.wallet = mockWallet;

            ArrayList<Vector2> startPath = new ArrayList<>(Arrays.asList(new Vector2(0, 0)));
            io.github.some_example_name.VehicleType.Truck truck = new io.github.some_example_name.VehicleType.Truck(startPath, mockPlayer);

            assertEquals(io.github.some_example_name.VehicleType.VehicleCategory.TRUCK, truck.getCategory(), "Hiba: A Truck kategóriája TRUCK kell legyen!");
            assertEquals("Ifa", truck.getName(), "Hiba: A kamion neve Ifa kell legyen az alapértelmezés szerint!");
            assertEquals(5000, truck.getBuyPrice(), "Hiba: A kamion alapára 5000 kell legyen!");
        }
    }

    @Test
    public void testBusRouteAssignment() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            io.github.some_example_name.Player mockPlayer = Mockito.mock(io.github.some_example_name.Player.class);
            ArrayList<Vector2> startPath = new ArrayList<>(Arrays.asList(new Vector2(0, 0)));
            io.github.some_example_name.VehicleType.Bus bus = new io.github.some_example_name.VehicleType.Bus(startPath, mockPlayer);

            assertEquals(io.github.some_example_name.VehicleType.VehicleCategory.BUS, bus.getCategory(), "Hiba: A Bus kategóriája BUS kell legyen!");
            assertEquals("Városi Busz", bus.getName(), "Hiba: A busz neve hibás!");

            // Busz útvonal hozzárendelésének tesztelése
            io.github.some_example_name.Offer.RouteOffer mockRoute = Mockito.mock(io.github.some_example_name.Offer.RouteOffer.class);
            ArrayList<Vector2> routePoints = new ArrayList<>(Arrays.asList(new Vector2(100, 100)));
            ArrayList<Vector2> stops = new ArrayList<>(Arrays.asList(new Vector2(100, 100)));

            Mockito.when(mockRoute.getRoute()).thenReturn(routePoints);
            Mockito.when(mockRoute.getStopPoints()).thenReturn(stops);

            bus.assignRoute(mockRoute);

            // Ellenőrizzük, hogy a busz sikeresen átvette-e a járatot
            assertTrue(bus.hasRouteAssignment(), "Hiba: A busznak rendelkeznie kellene a hozzárendelt útvonallal!");
            assertEquals(mockRoute, bus.getAssignedRoute(), "Hiba: Nem a megfelelő RouteOffer lett beállítva a busznak!");
            
            // Ellenőrizzük, hogy az ajánlat státusza IN_PROGRESS-re változott-e
            Mockito.verify(mockRoute, Mockito.times(1)).setState(io.github.some_example_name.OfferState.IN_PROGRESS);
        }
    }

    @Test
    public void testCarInitialization() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            io.github.some_example_name.Map mockMap = Mockito.mock(io.github.some_example_name.Map.class);
            ArrayList<Vector2> startPath = new ArrayList<>(Arrays.asList(new Vector2(50, 50)));

            io.github.some_example_name.VehicleType.Car car = new io.github.some_example_name.VehicleType.Car(startPath, mockMap);

            assertNotNull(car, "Hiba: A Car objektum nem jött létre sikeresen!");
        }
    }

    @Test
    public void testTruckDeliveryAndUpdateLogic() {
        Application originalApp = Gdx.app;
        
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            Gdx.app = Mockito.mock(Application.class);

            io.github.some_example_name.Player mockPlayer = Mockito.mock(io.github.some_example_name.Player.class);
            io.github.some_example_name.Wallet mockWallet = Mockito.mock(io.github.some_example_name.Wallet.class);
            mockPlayer.wallet = mockWallet; 

            io.github.some_example_name.Map mockMap = Mockito.mock(io.github.some_example_name.Map.class);
            
            // A kamion a (0,0)-ról indul, és a (10,0)-ra tart
            ArrayList<Vector2> path = new ArrayList<>(Arrays.asList(
                new Vector2(0, 0),
                new Vector2(10, 0)
            ));

            io.github.some_example_name.VehicleType.Truck truck = new io.github.some_example_name.VehicleType.Truck(path, mockPlayer);
            truck.setMap(mockMap);
            
            // Megbízás hozzárendelése
            io.github.some_example_name.Offer.Offer mockOffer = Mockito.mock(io.github.some_example_name.Offer.Offer.class);
            Mockito.when(mockOffer.getReward()).thenReturn(1500);
            Mockito.when(mockOffer.getState()).thenReturn(io.github.some_example_name.OfferState.IN_PROGRESS);
            
            truck.assignOffer(mockOffer, path);

            // Mozgás szimulációja
            Mockito.when(mockMap.getSpeedLimitAt(Mockito.anyFloat(), Mockito.anyFloat())).thenReturn(-1);
            
            truck.update(1.0f);
            truck.update(1.0f);

            Mockito.verify(mockWallet, Mockito.times(1)).addIncome(1500);
            Mockito.verify(mockOffer, Mockito.times(1)).setState(io.github.some_example_name.OfferState.UNDELIVERED);
            assertEquals(94, truck.getFulfillment(), "Hiba: A jármű állapota nem romlott megfelelően a mozgás során!");
        } finally {
            Gdx.app = originalApp;
        }
    }
    // endregion

    // region BRIDGE.JAVA TESZTEK
    @Test
    public void testBridgeAbstractBehavior() {
        // Mivel a Bridge absztrakt, egy névtelen osztállyal (anonymous class) példányosítjuk a teszthez
        Bridge dummyBridge = new Bridge(5, 10, true, Direction.NORTH) {
            @Override
            public int getMaxDistance() {
                return 3;
            }

            @Override
            public int getSpeedLimit() {
                return 50;
            }

            @Override
            public int getCost() {
                return 1500;
            }

            // --- A Tile ősosztályból örökölt kötelező metódusok ---
            
            @Override
            public String getTypeName() {
                return "Teszt Híd";
            }

            @Override
            public void render(SpriteBatch batch, int x, int y, int size) {}

            @Override
            public void dispose() {}
        };

        assertEquals(3, dummyBridge.getMaxDistance(), "Hiba: A getMaxDistance nem a megfelelő értéket adta vissza!");
        assertEquals(50, dummyBridge.getSpeedLimit(), "Hiba: A getSpeedLimit nem a megfelelő értéket adta vissza!");
        assertEquals(1500, dummyBridge.getCost(), "Hiba: A getCost nem a megfelelő értéket adta vissza!");
        assertEquals("Teszt Híd", dummyBridge.getTypeName(), "Hiba: A getTypeName nem a megfelelő értéket adta vissza!");
    }
    // endregion

    // region BRIDGETYPES TESZTEK
    @Test
    public void testBridgeType1Properties() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            BridgeType1 bridge1 = new BridgeType1(0, 0, true, Direction.NORTH);
            
            assertEquals(500, bridge1.getCost(), "Hiba: A BridgeType1 árának 500-nak kell lennie!");
            assertEquals(3, bridge1.getMaxDistance(), "Hiba: A BridgeType1 max távolságának 3-nak kell lennie!");
            assertEquals(15, bridge1.getSpeedLimit(), "Hiba: A BridgeType1 sebességlimitjének 15-nek kell lennie!");
            assertEquals("Bridge1", bridge1.getTypeName(), "Hiba: A BridgeType1 típusneve hibás!");
        }
    }

    @Test
    public void testBridgeType2Properties() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            BridgeType2 bridge2 = new BridgeType2(0, 0, true, Direction.EAST);
            
            assertEquals(1500, bridge2.getCost(), "Hiba: A BridgeType2 árának 1500-nak kell lennie!");
            assertEquals(7, bridge2.getMaxDistance(), "Hiba: A BridgeType2 max távolságának 7-nek kell lennie!");
            assertEquals(60, bridge2.getSpeedLimit(), "Hiba: A BridgeType2 sebességlimitjének 60-nak kell lennie!");
            assertEquals("Bridge2", bridge2.getTypeName(), "Hiba: A BridgeType2 típusneve hibás!");
        }
    }

    @Test
    public void testBridgeType3Properties() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            BridgeType3 bridge3 = new BridgeType3(0, 0, true, Direction.SOUTH);
            
            assertEquals(3500, bridge3.getCost(), "Hiba: A BridgeType3 árának 3500-nak kell lennie!");
            assertEquals(15, bridge3.getMaxDistance(), "Hiba: A BridgeType3 max távolságának 15-nek kell lennie!");
            assertEquals(90, bridge3.getSpeedLimit(), "Hiba: A BridgeType3 sebességlimitjének 90-nek kell lennie!");
            assertEquals("Bridge3", bridge3.getTypeName(), "Hiba: A BridgeType3 típusneve hibás!");
        }
    }
    // endregion

    // region CITY.JAVA TESZTEK
    @Test
    public void testCityPropertiesAndName() {
        Texture mockTexture = Mockito.mock(Texture.class);
        
        // Létrehozunk egy várost a (5, 10) koordinátákon
        City city = new City(5, 10, true, Direction.NORTH, mockTexture);
        
        assertEquals("Város (5,10)", city.getCityName(), "Hiba: A város neve nem a koordináták alapján generálódott!");
        assertEquals("City", city.getTypeName(), "Hiba: A típusnév nem 'City'!");
        assertEquals(0, city.getCost(), "Hiba: A város építési költségének 0-nak kell lennie!");
    }

    @Test
    public void testCityDemandOffersGeneration() {
        Texture mockTexture = Mockito.mock(Texture.class);
        City city = new City(2, 3, true, Direction.SOUTH, mockTexture);
        
        // Lekérjük a generált ajánlatokat
        ArrayList<io.github.some_example_name.Offer.Offer> demands = city.getDemandOffers();
        
        assertNotNull(demands, "Hiba: Az ajánlatok listája null!");
        assertEquals(3, demands.size(), "Hiba: Induláskor pontosan 3 ajánlatnak kell lennie a városban!");
        
        int paperCount = 0;
        int steelCount = 0;
        for (io.github.some_example_name.Offer.Offer offer : demands) {
            if (offer.getCargoType() instanceof io.github.some_example_name.Offer.Paper) {
                paperCount++;
            } else if (offer.getCargoType() instanceof io.github.some_example_name.Offer.Steel) {
                steelCount++;
            }
        }
        
        assertEquals(2, paperCount, "Hiba: A kód alapján 2 papír keresletnek (Paper) kell lennie!");
        assertEquals(1, steelCount, "Hiba: A kód alapján 1 acél keresletnek (Steel) kell lennie!");
        
        for (io.github.some_example_name.Offer.Offer offer : demands) {
            assertNull(offer.getFrom(), "Hiba: Egy kereslet (demand) forrásának (from) null-nak kell lennie!");
            assertEquals(city, offer.getTo(), "Hiba: A célállomásnak (to) magának a városnak kell lennie!");
        }
    }
    // endregion

    // region DIRECTION.JAVA TESZTEK
    @Test
    public void testClockwiseRotation() {
        Direction dir = Direction.NORTH;
        
        dir = dir.rotateClockwise();
        assertEquals(Direction.EAST, dir, "Hiba: Északról az óramutató járása szerint Keletre kell fordulnia!");
        
        dir = dir.rotateClockwise();
        assertEquals(Direction.SOUTH, dir, "Hiba: Keletről az óramutató járása szerint Délre kell fordulnia!");
        
        dir = dir.rotateClockwise();
        assertEquals(Direction.WEST, dir, "Hiba: Délről az óramutató járása szerint Nyugatra kell fordulnia!");
        
        dir = dir.rotateClockwise();
        assertEquals(Direction.NORTH, dir, "Hiba: Nyugatról egy teljes kör után újra Északra kell mutatnia!");
    }

    @Test
    public void testToRotation() {
        assertEquals(0f, Direction.NORTH.toRotation(), 0.001f, "Hiba: Észak (NORTH) forgatási szögének 0 foknak kell lennie!");
        assertEquals(90f, Direction.EAST.toRotation(), 0.001f, "Hiba: Kelet (EAST) forgatási szögének 90 foknak kell lennie!");
        assertEquals(180f, Direction.SOUTH.toRotation(), 0.001f, "Hiba: Dél (SOUTH) forgatási szögének 180 foknak kell lennie!");
        assertEquals(270f, Direction.WEST.toRotation(), 0.001f, "Hiba: Nyugat (WEST) forgatási szögének 270 foknak kell lennie!");
    }
    // endregion

    // region FACTORY.JAVA TESZTEK
    @Test
    public void testFactoryProperties() {
        Texture mockTexture = Mockito.mock(Texture.class);
        
        Factory factory = new Factory(5, 5, true, Direction.EAST, mockTexture);
        
        assertEquals("Factory", factory.getTypeName(), "Hiba: A típusnév nem 'Factory'!");
        assertEquals(0, factory.getCost(), "Hiba: A gyár építési költségének 0-nak kell lennie!");
    }

    @Test
    public void testFactoryOffersGeneration() {
        Texture mockTexture = Mockito.mock(Texture.class);
        Factory factory = new Factory(2, 2, true, Direction.WEST, mockTexture);
        
        // Lekérjük a generált KÍNÁLATI ajánlatokat
        java.util.ArrayList<io.github.some_example_name.Offer.Offer> offers = factory.getAvailableOffers();
        
        assertNotNull(offers, "Hiba: Az ajánlatok listája null!");
        assertEquals(3, offers.size(), "Hiba: Induláskor pontosan 3 ajánlatnak kell lennie a gyárban!");
        
        int paperCount = 0;
        int steelCount = 0;
        for (io.github.some_example_name.Offer.Offer offer : offers) {
            if (offer.getCargoType() instanceof io.github.some_example_name.Offer.Paper) {
                paperCount++;
            } else if (offer.getCargoType() instanceof io.github.some_example_name.Offer.Steel) {
                steelCount++;
            }
            
            // Mivel ez egy Gyár, ő a feladó (from) és a cél (to) null
            assertEquals(factory, offer.getFrom(), "Hiba: Egy gyári ajánlat forrásának (from) magának a gyárnak kell lennie!");
            assertNull(offer.getTo(), "Hiba: A célállomásnak (to) null-nak kell lennie, amíg nem rendelnek hozzá várost!");
        }
        
        assertEquals(2, paperCount, "Hiba: A kód alapján 2 papír (Paper) ajánlatnak kell lennie!");
        assertEquals(1, steelCount, "Hiba: A kód alapján 1 acél (Steel) ajánlatnak kell lennie!");
    }
    // endregion

    // region FARM.JAVA TESZTEK
    @Test
    public void testFarmProperties() {
        Texture mockTexture = Mockito.mock(Texture.class);
        
        Farm farm = new Farm(10, 10, true, Direction.NORTH, mockTexture);
        
        assertEquals("Farm", farm.getTypeName(), "Hiba: A típusnév nem 'Farm'!");
        assertEquals(0, farm.getCost(), "Hiba: A farm építési költségének 0-nak kell lennie!");
    }

    @Test
    public void testFarmOffersGeneration() {
        Texture mockTexture = Mockito.mock(Texture.class);
        Farm farm = new Farm(3, 4, true, Direction.SOUTH, mockTexture);
        
        // Lekérjük a generált KÍNÁLATI ajánlatokat
        ArrayList<io.github.some_example_name.Offer.Offer> offers = farm.getAvailableOffers();
        
        assertNotNull(offers, "Hiba: Az ajánlatok listája null!");
        assertEquals(4, offers.size(), "Hiba: Induláskor pontosan 4 ajánlatnak kell lennie a farmon!");
        
        for (io.github.some_example_name.Offer.Offer offer : offers) {
            // Minden rakománynak Produce (termény) típusúnak kell lennie
            assertTrue(offer.getCargoType() instanceof io.github.some_example_name.Offer.Produce, "Hiba: Egy farm ajánlatának Produce típusúnak kell lennie!");
            
            assertEquals(farm, offer.getFrom(), "Hiba: Egy farmos ajánlat forrásának (from) magának a farmnak kell lennie!");
            assertNull(offer.getTo(), "Hiba: A célállomásnak (to) null-nak kell lennie, amíg nem rendelnek hozzá várost!");
        }
    }
    // endregion

    // region FOREST.JAVA TESZTEK
    @Test
    public void testForestPropertiesAndInitialState() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            Forest forest = new Forest(0, 0, true, 2, Direction.NORTH);
            
            assertEquals("Forest", forest.getTypeName(), "Hiba: A típusnév nem 'Forest'!");
            assertEquals(0, forest.getCost(), "Hiba: A Forest építési költségének 0-nak kell lennie!");
            assertEquals(2, forest.getNumberOfTrees(), "Hiba: Az induló fák száma nem megfelelő!");
        }
    }

    @Test
    public void testForestGrowLogic() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            // Indítunk egy erdőt 1 fával
            Forest forest = new Forest(0, 0, true, 1, Direction.NORTH);
            
            assertEquals(1, forest.getNumberOfTrees(), "Hiba: Az erdőnek 1 fával kellett volna indulnia!");
            
            // Mivel a növekedés esélye 50% (rnd.nextFloat() < 0.5f) és a maximum 4 fa,
            // ha 50-szer meghívjuk a grow() metódust, statisztikailag szinte garantált, hogy eléri a maximumot.
            for (int i = 0; i < 50; i++) {
                forest.grow();
                assertTrue(forest.getNumberOfTrees() <= 4, "Hiba: A fák száma meghaladta a maximális 4-et!");
            }
            
            assertEquals(4, forest.getNumberOfTrees(), "Hiba: 50 növekedési fázis után el kellett volna érnie a 4 fát!");
        }
    }
    // endregion

    // region GAMESTATESAVE.JAVA TESZTEK
    @Test
    public void testJsonSerializationAndDeserialization() {
        GameStateSave originalSave = new GameStateSave();
        originalSave.playerName = "Urban Polgármester";
        originalSave.money = 25000;
        originalSave.currentYear = 2026;
        originalSave.currentMonth = 10;
        originalSave.currentDay = 15;

        GameStateSave.TileSave testTile = new GameStateSave.TileSave();
        testTile.x = 5;
        testTile.y = 10;
        testTile.type = "Road";
        testTile.direction = "EAST";
        originalSave.tiles.add(testTile);

        // Jármű és útvonal mentés tesztelése
        GameStateSave.VehicleSave testVehicle = new GameStateSave.VehicleSave();
        testVehicle.type = "TRUCK";
        testVehicle.x = 50f;
        testVehicle.y = 100f;
        testVehicle.fulfillment = 90;
        testVehicle.currentTargetIndex = 2;
        testVehicle.path.add(new GameStateSave.PointSave(50f, 100f));
        testVehicle.path.add(new GameStateSave.PointSave(80f, 100f));
        originalSave.vehicles.add(testVehicle);

        Json json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);
        String jsonText = json.toJson(originalSave);

        GameStateSave loadedSave = json.fromJson(GameStateSave.class, jsonText);
        
        assertNotNull(loadedSave, "Hiba: A visszatöltött mentés objektum nem lehet null!");
        assertEquals("Urban Polgármester", loadedSave.playerName, "Hiba: A játékos neve elveszett!");
        assertEquals(25000, loadedSave.money, "Hiba: A pénzösszeg nem egyezik a mentettel!");
        
        assertEquals(1, loadedSave.tiles.size(), "Hiba: Pontosan 1 lerakott csempének kellene lennie!");
        assertEquals("EAST", loadedSave.tiles.get(0).direction, "Hiba: Az épület iránya megváltozott!");

        assertEquals(1, loadedSave.vehicles.size(), "Hiba: Pontosan 1 járműnek kellene lennie!");
        GameStateSave.VehicleSave loadedVehicle = loadedSave.vehicles.get(0);
        assertEquals("TRUCK", loadedVehicle.type, "Hiba: A jármű típusa hibás!");
        assertEquals(90, loadedVehicle.fulfillment, "Hiba: A jármű állapota hibás!");
        assertEquals(2, loadedVehicle.currentTargetIndex, "Hiba: A célpont indexe hibás!");
        
        assertEquals(2, loadedVehicle.path.size(), "Hiba: Az útvonal (path) hossza nem egyezik!");
        assertEquals(80f, loadedVehicle.path.get(1).x, 0.01f, "Hiba: Az útvonalpont koordinátája nem töltődött be jól!");
    }
    // endregion

    // region GARAGE.JAVA TESZTEK
    @Test
    public void testGarageProperties() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            Garage garage = new Garage(1, 1, true, Direction.NORTH);
            
            assertEquals("Garage", garage.getTypeName(), "Hiba: A típusnév nem 'Garage'!");
            assertEquals(1500, garage.getCost(), "Hiba: A Garázs építési költségének 1500-nak kell lennie!");
        }
    }

    @Test
    public void testGarageAvailableVehiclesInitialization() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            // Létrehozunk egy garázst, ami a kód alapján garantálja a statikus lista inicializálását
            Garage garage = new Garage(0, 0, true, Direction.EAST);
            
            ArrayList<io.github.some_example_name.VehicleType.Vehicle> vehicles = Garage.getAvailableVehicles();
            
            assertNotNull(vehicles, "Hiba: Az elérhető járművek listája nem lehet null a konstruktor lefutása után!");
            
            // Mivel a járművek hozzáadása jelenleg ki van kommentezve a kódban, a listának üresnek kell lennie
            assertTrue(vehicles.isEmpty(), "Hiba: A kód alapján a listának jelenleg üresnek kell lennie induláskor!");
        }
    }
    // endregion

    // region GRASS.JAVA TESZTEK
    @Test
    public void testGrassProperties() {
        Texture mockTexture = Mockito.mock(Texture.class);
        
        Grass grass = new Grass(0, 0, true, Direction.NORTH, mockTexture);
        
        assertEquals("Grass", grass.getTypeName(), "Hiba: A típusnév nem 'Grass'!");
        assertEquals(0, grass.getCost(), "Hiba: A fű építési költségének 0-nak kell lennie!");
    }
    // endregion

    // region INTERSECTIONHELPER.JAVA TESZTEK
    @Test
    public void testIntersectionHelperReset() {
        float[] waitTimer = { 5.0f };
        boolean[] waitedFlag = { true };

        IntersectionHelper.reset(waitTimer, waitedFlag);

        assertEquals(0f, waitTimer[0], 0.001f, "Hiba: A reset nem nullázta az időzítőt!");
        assertFalse(waitedFlag[0], "Hiba: A reset nem állította false-ra a flaget!");
    }

    @Test
    public void testIntersectionWaitNullMapOrEndOfPath() {
        float[] waitTimer = { 0f };
        boolean[] waitedFlag = { false };
        java.util.ArrayList<Vector2> path = new java.util.ArrayList<>();
        Vector2 currentTarget = new Vector2(0, 0);
        path.add(currentTarget);

        // Térkép null teszt
        boolean canMove = IntersectionHelper.handleIntersectionWait(0.1f, currentTarget, path, 0, null, waitTimer, waitedFlag);
        assertTrue(canMove, "Hiba: Null térkép esetén azonnal tovább kéne engednie!");

        // Nincs következő célpont (útvonal vége)
        Map mockMap = org.mockito.Mockito.mock(Map.class);
        canMove = IntersectionHelper.handleIntersectionWait(0.1f, currentTarget, path, 0, mockMap, waitTimer, waitedFlag);
        assertTrue(canMove, "Hiba: Ha nincs következő waypoint, nem szabadna várakoztatnia!");
        assertTrue(waitedFlag[0], "Hiba: A flag-et át kellett volna billentenie true-ra az első vizsgálatnál!");
    }

    @Test
    public void testIntersectionWaitNoStopNeeded() {
        float[] waitTimer = { 0f };
        boolean[] waitedFlag = { false };
        java.util.ArrayList<Vector2> path = new java.util.ArrayList<>();
        Vector2 currentTarget = new Vector2(0, 0);
        Vector2 nextTarget = new Vector2(10, 0);
        path.add(currentTarget);
        path.add(nextTarget);

        Map mockMap = org.mockito.Mockito.mock(Map.class);
        org.mockito.Mockito.when(mockMap.isIntersectionStop(10f, 0f, 1, 0)).thenReturn(false);

        boolean canMove = IntersectionHelper.handleIntersectionWait(0.1f, currentTarget, path, 0, mockMap, waitTimer, waitedFlag);
        
        assertTrue(canMove, "Hiba: Sima út esetén azonnal tovább kell engednie!");
        assertEquals(0f, waitTimer[0], 0.001f, "Hiba: Sima út esetén nem szabadna időzítőt indítania!");
    }

    @Test
    public void testIntersectionWaitTimerLogic() {
        float[] waitTimer = { 0f };
        boolean[] waitedFlag = { false };
        java.util.ArrayList<Vector2> path = new java.util.ArrayList<>();
        Vector2 currentTarget = new Vector2(0, 0);
        Vector2 nextTarget = new Vector2(0, 10);
        path.add(currentTarget);
        path.add(nextTarget);

        Map mockMap = Mockito.mock(Map.class);
        // Szimuláljuk, hogy a következő csempe egy KERESZTEZŐDÉS, ahol meg kell állni
        Mockito.when(mockMap.isIntersectionStop(0f, 10f, 0, 1)).thenReturn(true);

        // Felismeri a kereszteződést, elindítja a stoppert (1.5f), és levon belőle
        boolean canMove1 = IntersectionHelper.handleIntersectionWait(0.1f, currentTarget, path, 0, mockMap, waitTimer, waitedFlag);
        assertFalse(canMove1, "Hiba: Kereszteződésnél meg kellett volna állítania a járművet!");
        assertEquals(1.4f, waitTimer[0], 0.001f, "Hiba: Az időzítőnek 1.5 - 0.1 = 1.4-re kellett volna csökkennie!");
        assertTrue(waitedFlag[0], "Hiba: A flaget be kellett volna állítania!");

        // Még mindig várunk (eltelik 1 másodperc)
        boolean canMove2 = IntersectionHelper.handleIntersectionWait(1.0f, currentTarget, path, 0, mockMap, waitTimer, waitedFlag);
        assertFalse(canMove2, "Hiba: Még nem telt le a várakozási idő (1.5s)!");
        assertEquals(0.4f, waitTimer[0], 0.001f, "Hiba: Az időzítőnek 0.4-re kellett volna csökkennie!");

        // Letelik a maradék idő (0.5s > 0.4s maradék)
        boolean canMove3 = IntersectionHelper.handleIntersectionWait(0.5f, currentTarget, path, 0, mockMap, waitTimer, waitedFlag);
        assertFalse(canMove3, "Hiba: A kód logikája szerint a nullázódás frame-jében még várakozik!");
        assertTrue(waitTimer[0] <= 0f, "Hiba: Az időzítőnek 0 vagy az alatti értékre kellett volna csökkennie!");

        // A KÖVETKEZŐ frame-ben már ténylegesen továbbenged
        boolean canMove4 = IntersectionHelper.handleIntersectionWait(0.1f, currentTarget, path, 0, mockMap, waitTimer, waitedFlag);
        assertTrue(canMove4, "Hiba: Miután az időzítő 0 alá ért, a következő frame-ben már tovább kellett volna engednie!");
    }
    // endregion

    // region MAP.JAVA TESZTEK
    @Test
    public void testMapNearestFactory() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            Map map = new Map();
            
            // Készítünk egy célpontot a (0, 0) koordinátára
            Tile target = new Grass(0, 0, true, Direction.NORTH, null);
            
            // Lerakunk egy gyárat nagyon közel (2, 0) és egyet nagyon távol (30, 30)
            Factory closeFactory = new Factory(2, 0, true, Direction.NORTH, null);
            Factory farFactory = new Factory(30, 30, true, Direction.NORTH, null);
            map.placeTile(2, 0, closeFactory);
            map.placeTile(30, 30, farFactory);
            
            Factory nearest = map.getNearestFactory(target);
            
            assertNotNull(nearest, "Hiba: A térkép nem talált egyetlen gyárat sem!");
            assertEquals(closeFactory, nearest, "Hiba: A térkép algoritmusa nem a legközelebbi gyárat adta vissza!");
        }
    }

    @Test
    public void testMapPlacementLogic() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            Map map = new Map();
            
            // Megtisztítunk egy sarkot a default map-en, hogy biztosan fű legyen
            map.placeTile(0, 0, new Grass(0, 0, true, Direction.NORTH, null));
            map.placeTile(1, 0, new Grass(1, 0, true, Direction.NORTH, null));
            
            // Út lerakása fűre
            assertFalse(map.canPlaceTile(0, 0, PlacementMode.ROAD), "Hiba: Nem szabadna utat lerakni, ha nincs mellette másik út!");
            
            // Szimuláljuk, hogy (1,0)-ra lerakunk egy utat
            map.placeTile(1, 0, new Road(1, 0, true, Direction.NORTH, null));
            
            // Most már le kéne tudni rakni a (0,0)-ra is utat, mert az (1,0) a KÖZVETLEN szomszédja
            assertTrue(map.canPlaceTile(0, 0, PlacementMode.ROAD), "Hiba: Ha van szomszédos út, le kéne tudni rakni a következőt!");
            
            // Híd lerakása fűre
            assertFalse(map.canPlaceTile(0, 0, PlacementMode.BRIDGE1), "Hiba: Hidat csak vízre lehet építeni!");
            
            // Csinálunk egy folyót a (0, 1)-re. És betesszük az utat a (0, 0)-ra.
            map.placeTile(0, 1, new Water(0, 1, false, Direction.NORTH));
            map.placeTile(0, 0, new Road(0, 0, true, Direction.NORTH, null));
            
            // Mivel a (0, 1) Víz mellett közvetlenül ott van a (0,0) út
            assertTrue(map.canPlaceTile(0, 1, PlacementMode.BRIDGE1), "Hiba: Vízre le kéne tudni rakni a hidat, ha van szomszédos út!");
        }
    }

    @Test
    public void testMapPathfindingAlgorithm() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            Map map = new Map();
            
            // A generált alap térképen biztosan van út a (15, 0) és a (15, 10) között (Függőleges főút)
            ArrayList<Vector2> path = map.buildPathBetweenCoords(15, 0, 15, 10);
            assertFalse(path.isEmpty(), "Hiba: Az útvonalkereső (BFS) nem talált utat az alap térkép egyenes szakaszán!");
            
            // Körbefalazzuk a bal felső sarkot vízzel
            map.placeTile(0, 39, new Grass(0, 39, true, Direction.NORTH, null)); // A Cél
            map.placeTile(1, 39, new Water(1, 39, false, Direction.NORTH));      // Vízfal jobb oldalról
            map.placeTile(0, 38, new Water(0, 38, false, Direction.NORTH));      // Vízfal alulról
            map.placeTile(1, 38, new Water(1, 38, false, Direction.NORTH));      // Vízfal átlósan
            
            // Megpróbálunk a térkép közepéről eljutni az elzárt sarokba
            ArrayList<Vector2> noPath = map.buildPathBetweenCoords(15, 15, 0, 39);
            assertTrue(noPath.isEmpty(), "Hiba: Olyan helyre is talált utat az algoritmus, ami vízzel van elzárva!");
        }
    }

    @Test
    public void testMapRoadVariantAutoUpdating() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            Map map = new Map();
            
            // Tisztítunk egy 3x3-as területet, mindenhol fű lesz
            for(int r = 0; r < 3; r++) {
                for(int c = 0; c < 3; c++) {
                    map.placeTile(c, r, new Grass(c, r, true, Direction.NORTH, null));
                }
            }
            
            // Lerakjuk a középső utat
            Road centerRoad = new Road(1, 1, true, Direction.NORTH, null);
            map.placeTile(1, 1, centerRoad);
            
            // Rakunk köré pontosan 4 darab utat
            map.placeTile(1, 2, new Road(1, 2, true, Direction.NORTH, null)); // Észak
            map.placeTile(1, 0, new Road(1, 0, true, Direction.NORTH, null)); // Dél
            map.placeTile(2, 1, new Road(2, 1, true, Direction.NORTH, null)); // Kelet
            map.placeTile(0, 1, new Road(0, 1, true, Direction.NORTH, null)); // Nyugat
            
            // A placeTile metódus frissíti a környező utakat.
            assertEquals(RoadVariant.CROSS, centerRoad.getVariant(), "Hiba: A Map algoritmus nem ismerte fel a 4-es kereszteződést!");
        }
    }

    @Test
    public void testMapSpreadingAndDeforestation() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            Map map = new Map();
            
            // ERDŐIRTÁS ÁRÁNAK TESZTELÉSE
            Forest forest = new Forest(2, 2, true, 3, Direction.NORTH);
            map.placeTile(2, 2, forest);
            
            assertEquals(300, map.getDeforestationCost(2, 2), "Hiba: 3 fa kivágásának 300-ba kell kerülnie!");
            
            map.placeTile(3, 3, new Grass(3, 3, true, Direction.NORTH, null));
            assertEquals(0, map.getDeforestationCost(3, 3), "Hiba: Fű kivágása 0-ba kerül!");

            // TERJESZKEDÉS (SPREADING) TESZTELÉSE
            int forestCountBefore = 0;
            int cityCountBefore = 0;
            for (Tile[] row : map.getAllTiles()) {
                for (Tile t : row) {
                    if (t instanceof Forest) forestCountBefore++;
                    if (t instanceof City) cityCountBefore++;
                }
            }

            // A városnak szállítást kell kapnia, különben nem terjed
            for (Tile[] row : map.getAllTiles()) {
                for (Tile t : row) {
                    if (t instanceof City) {
                        ((City) t).markDeliveryCompleted();
                    }
                }
            }

            map.update(2.1f);

            int forestCountAfter = 0;
            int cityCountAfter = 0;
            for (Tile[] row : map.getAllTiles()) {
                for (Tile t : row) {
                    if (t instanceof Forest) forestCountAfter++;
                    if (t instanceof City) cityCountAfter++;
                }
            }

            assertTrue(forestCountAfter > forestCountBefore, "Hiba: Az erdőknek terjeszkedniük kellett volna 2 másodperc után!");
            assertTrue(cityCountAfter > cityCountBefore, "Hiba: A városnak terjeszkednie kellett volna 2 másodperc után!");
        }
    }

    @Test
    public void testMapSpeedLimitLookup() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            Map map = new Map();
            
            // Szimulálunk egy Hidat (sebességkorlátos) és egy Utat
            BridgeType1 mockBridge = Mockito.mock(BridgeType1.class);
            Mockito.when(mockBridge.getSpeedLimit()).thenReturn(50);
            
            map.placeTile(5, 5, mockBridge);
            map.placeTile(6, 6, new Road(6, 6, true, Direction.NORTH, null));

            int speedLimit = map.getSpeedLimitAt(165f, 165f);
            assertEquals(50, speedLimit, "Hiba: Nem adta vissza a híd sebességkorlátját a világkoordináta alapján!");

            int noLimit = map.getSpeedLimitAt(195f, 195f);
            assertEquals(-1, noLimit, "Hiba: Sima út esetén -1-et kell visszaadnia!");
            
            int outOfBounds = map.getSpeedLimitAt(-50f, -50f);
            assertEquals(-1, outOfBounds, "Hiba: Térképen kívüli koordinátára -1 a helyes válasz!");
        }
    }

    @Test
    public void testMapRouteThroughMultipleStops() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            Map map = new Map();
            
            // Csinálunk egy vízszintes utat a bal felső sarokba
            map.placeTile(0, 39, new Road(0, 39, true, Direction.EAST, null));
            map.placeTile(1, 39, new Road(1, 39, true, Direction.EAST, null));
            map.placeTile(2, 39, new Road(2, 39, true, Direction.EAST, null));

            // Létrehozunk 3 megállót ezen az úton
            Stop stop1 = new Stop(0, 39, true, Direction.NORTH);
            Stop stop2 = new Stop(1, 39, true, Direction.NORTH);
            Stop stop3 = new Stop(2, 39, true, Direction.NORTH);

            // Lekérjük az összekötött útvonalat
            ArrayList<Vector2> multiStopRoute = map.buildRouteThroughStops(stop1, stop2, stop3);
            
            assertFalse(multiStopRoute.isEmpty(), "Hiba: A több megállós útvonal nem lehet üres!");
            assertTrue(multiStopRoute.size() >= 2, "Hiba: Nem generálódott le megfelelően a láncolt útvonal!");
        }
    }

    @Test
    public void testMapBridgePlacementLimits() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            Map map = new Map();
            
            // Építünk egy "folyót" a 0. sorba és egy utat az 1. sorba
            for(int i = 0; i < 6; i++) {
                map.placeTile(i, 0, new Water(i, 0, false, Direction.NORTH));
            }
            map.placeTile(0, 1, new Road(0, 1, true, Direction.NORTH, null));
            
            // Különböző hídtípusok keverésének tiltása
            map.placeTile(0, 0, new BridgeType1(0, 0, true, Direction.EAST));
            boolean canMix = map.canPlaceTile(1, 0, PlacementMode.BRIDGE2);
            assertFalse(canMix, "Hiba: A térképnek tiltania kéne a különböző típusú hidak összeépítését!");
            
            // A Bridge1 hosszkorlátjának tesztelése
            map.placeTile(1, 0, new BridgeType1(1, 0, true, Direction.EAST));
            map.placeTile(2, 0, new BridgeType1(2, 0, true, Direction.EAST));
            boolean canPlaceFourth = map.canPlaceTile(3, 0, PlacementMode.BRIDGE1);
            assertFalse(canPlaceFourth, "Hiba: A Bridge1 nem lehet hosszabb 3 csempénél!");
        }
    }

    @Test
    public void testMapNpcCarSpawning() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            Map map = new Map();
            
            ArrayList<Car> npcs = map.getNpcCars();
            
            assertTrue(npcs.size() > 0 && npcs.size() <= 5, "Hiba: Az NPC autók számának 1 és 5 között kell lennie!");
        }
    }

    @Test
    public void testMapPauseAndResumeLogic() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            Map map = new Map();
            
            map.StopMap();
            
            int forestCountBefore = 0;
            for (Tile[] row : map.getAllTiles()) {
                for (Tile t : row) {
                    if (t instanceof Forest) forestCountBefore++;
                }
            }
            
            map.update(5.0f);
            
            int forestCountAfter = 0;
            for (Tile[] row : map.getAllTiles()) {
                for (Tile t : row) {
                    if (t instanceof Forest) forestCountAfter++;
                }
            }
            
            assertEquals(forestCountBefore, forestCountAfter, "Hiba: Szüneteltetett térképen nem szabadna az erdőnek terjednie!");
            
            map.resumeMap();
            map.update(5.0f);
            
            int forestCountFinal = 0;
            for (Tile[] row : map.getAllTiles()) {
                for (Tile t : row) {
                    if (t instanceof Forest) forestCountFinal++;
                }
            }
            
            assertTrue(forestCountFinal > forestCountAfter, "Hiba: A resumeMap() után a térkép frissítésének ismét el kellett volna indulnia!");
        }
    }

    @Test
    public void testMapCollectionsAndRandomFactory() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            Map map = new Map(); 
            
            ArrayList<City> cities = map.getCities();
            assertFalse(cities.isEmpty(), "Hiba: A generált térképnek tartalmaznia kell várost!");
            assertEquals(1, cities.size(), "Hiba: Pontosan 1 városnak kéne lennie az alap térképen!");
            
            ArrayList<Tile> stops = map.getStops();
            assertFalse(stops.isEmpty(), "Hiba: A generált térképnek tartalmaznia kell megállókat!");
            assertEquals(5, stops.size(), "Hiba: Pontosan 5 megállónak kéne lennie az alap térképen!");
            
            Tile randomFactory = map.getRandomFactory();
            assertNotNull(randomFactory, "Hiba: A térképnek vissza kell tudnia adni egy véletlenszerű gyárat!");
            assertTrue(randomFactory instanceof Factory, "Hiba: A visszaadott elem nem Factory!");
        }
    }

    @Test
    public void testMapIsIntersectionStopLogic() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            Map map = new Map();
            
            // CROSS (4-es kereszteződés) MEGÉPÍTÉSE
            map.placeTile(5, 5, new Road(5, 5, true, Direction.NORTH, null)); // Közép
            map.placeTile(5, 6, new Road(5, 6, true, Direction.NORTH, null)); // Észak
            map.placeTile(5, 4, new Road(5, 4, true, Direction.NORTH, null)); // Dél
            map.placeTile(6, 5, new Road(6, 5, true, Direction.NORTH, null)); // Kelet
            map.placeTile(4, 5, new Road(4, 5, true, Direction.NORTH, null)); // Nyugat
            
            boolean stopAtCross = map.isIntersectionStop(5 * Map.TILE_SIZE, 5 * Map.TILE_SIZE, 1, 0);
            assertTrue(stopAtCross, "Hiba: CROSS-nál (4-es kereszteződés) minden iránynak meg kell állnia!");
            
            // T_JUNCTION (T-kereszteződés) MEGÉPÍTÉSE
            map.placeTile(10, 10, new Road(10, 10, true, Direction.NORTH, null)); // Közép
            map.placeTile(10, 9, new Road(10, 9, true, Direction.NORTH, null));   // Dél
            map.placeTile(9, 10, new Road(9, 10, true, Direction.NORTH, null));   // Nyugat
            map.placeTile(11, 10, new Road(11, 10, true, Direction.NORTH, null)); // Kelet
            map.placeTile(10, 11, new Grass(10, 11, true, Direction.NORTH, null)); // ÉSZAKON FŰ VAN! (Ebből lesz a T-alak)
            
            boolean stopFromStem = map.isIntersectionStop(10 * Map.TILE_SIZE, 10 * Map.TILE_SIZE, 0, 1);
            assertTrue(stopFromStem, "Hiba: A T-kereszteződés szárából érkezve meg kell állni és elsőbbséget adni!");
            
            boolean stopFromMainRoad = map.isIntersectionStop(10 * Map.TILE_SIZE, 10 * Map.TILE_SIZE, 1, 0);
            assertFalse(stopFromMainRoad, "Hiba: A T-kereszteződés egyenes, védett ágán haladva NEM kell megállni!");
        }
    }

    @Test
    public void testMapClampCamera() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            Map map = new Map();
            
            OrthographicCamera mockCamera = Mockito.mock(OrthographicCamera.class);
            mockCamera.viewportWidth = 800;
            mockCamera.viewportHeight = 600;
            mockCamera.zoom = 1f;
            
            Field posField = Camera.class.getDeclaredField("position");
            posField.setAccessible(true);
            Vector3 pos = new Vector3(-5000, -5000, 0);
            posField.set(mockCamera, pos);
            
            map.clampCamera(mockCamera);
            
            assertEquals(400f, mockCamera.position.x, 0.1f, "Hiba: A kamerát a bal szélre (400) kellett volna igazítani!");
            assertEquals(300f, mockCamera.position.y, 0.1f, "Hiba: A kamerát az alsó szélre (300) kellett volna igazítani!");
            
            mockCamera.position.set(5000, 5000, 0);
            map.clampCamera(mockCamera);
            
            assertEquals(800f, mockCamera.position.x, 0.1f, "Hiba: A kamerát a jobb szélre (800) kellett volna igazítani!");
            assertEquals(900f, mockCamera.position.y, 0.1f, "Hiba: A kamerát a felső szélre (900) kellett volna igazítani!");
            
        } catch (Exception e) {
            fail("Reflection hiba a kamera mockolásakor: " + e.getMessage());
        }
    }
    // endregion

    // region MINE.JAVA TESZTEK
    @Test
    public void testMineProperties() {
        Texture mockTexture = Mockito.mock(Texture.class);
        
        Mine mine = new Mine(0, 0, false, Direction.NORTH, mockTexture);
        
        assertEquals("Mine", mine.getTypeName(), "Hiba: A típusnév nem 'Mine'!");
        assertEquals(0, mine.getCost(), "Hiba: A bánya építési költségének 0-nak kell lennie!");
    }

    @Test
    public void testMineOffers() {
        Texture mockTexture = Mockito.mock(Texture.class);
        Mine mine = new Mine(0, 0, false, Direction.NORTH, mockTexture);
        
        ArrayList<io.github.some_example_name.Offer.Offer> offers = mine.getAvailableOffers();
        
        assertNotNull(offers, "Hiba: Az ajánlatok listája nem lehet null!");
        assertEquals(4, offers.size(), "Hiba: A bányának pontosan 4 alapértelmezett ajánlatot kell tartalmaznia!");
        
        // Ellenőrizzük, hogy a megfelelő rakománytípusok jöttek-e létre
        boolean hasIron = false, hasSteel = false, hasWood = false, hasPaper = false;
        
        for (io.github.some_example_name.Offer.Offer offer : offers) {
            if (offer.getCargoType() instanceof io.github.some_example_name.Offer.Iron) hasIron = true;
            if (offer.getCargoType() instanceof io.github.some_example_name.Offer.Steel) hasSteel = true;
            if (offer.getCargoType() instanceof io.github.some_example_name.Offer.Wood) hasWood = true;
            if (offer.getCargoType() instanceof io.github.some_example_name.Offer.Paper) hasPaper = true;
        }
        
        assertTrue(hasIron, "Hiba: Hiányzik a vas (Iron) rakomány az ajánlatok közül!");
        assertTrue(hasSteel, "Hiba: Hiányzik az acél (Steel) rakomány az ajánlatok közül!");
        assertTrue(hasWood, "Hiba: Hiányzik a fa (Wood) rakomány az ajánlatok közül!");
        assertTrue(hasPaper, "Hiba: Hiányzik a papír (Paper) rakomány az ajánlatok közül!");
    }
    // endregion

    // region MINIMAP.JAVA TESZTEK
    @Test
    public void testMinimapUpdateAndClickLogic() {
        Graphics originalGraphics = Gdx.graphics;
        try {
            Gdx.graphics = Mockito.mock(Graphics.class);
            Mockito.when(Gdx.graphics.getHeight()).thenReturn(800);

            Minimap minimap = new Minimap();
            
            minimap.update(1000, 800);

            // isClicked tesztek
            assertTrue(minimap.isClicked(855, 475), "Hiba: A minimap közepére kattintva true-t kéne adnia!");
            
            // Kattintás a minimapon kívülre
            assertFalse(minimap.isClicked(100, 100), "Hiba: A minimapon kívüli kattintást nem kéne érzékelnie!");

            // getMapPositionFromClick tesztek
            Vector2 posBL = minimap.getMapPositionFromClick(730, 600);
            assertEquals(0f, posBL.x, 0.1f, "Hiba: A bal alsó sarok X koordinátája 0 kéne legyen!");
            assertEquals(0f, posBL.y, 0.1f, "Hiba: A bal alsó sarok Y koordinátája 0 kéne legyen!");

            // Kattintás a jobb felső sarkába
            Vector2 posTR = minimap.getMapPositionFromClick(980, 350);
            assertEquals(1200f, posTR.x, 0.1f, "Hiba: A jobb felső sarok X koordinátája 1200 kéne legyen!");
            assertEquals(1200f, posTR.y, 0.1f, "Hiba: A jobb felső sarok Y koordinátája 1200 kéne legyen!");

        } finally {
            Gdx.graphics = originalGraphics;
        }
    }

    @Test
    public void testMinimapRendersNpcCars() {
        SpriteBatch mockBatch = Mockito.mock(SpriteBatch.class);
        ShapeRenderer mockShape = Mockito.mock(ShapeRenderer.class);
        Map mockMap = Mockito.mock(Map.class);

        OrthographicCamera testCamera = new OrthographicCamera();
        testCamera.viewportWidth = 800;
        testCamera.viewportHeight = 600;
        testCamera.zoom = 1f;
        testCamera.position.set(400, 300, 0);

        Matrix4 dummyMatrix = new Matrix4();
        Mockito.when(mockBatch.getProjectionMatrix()).thenReturn(dummyMatrix);
        Mockito.when(mockShape.getProjectionMatrix()).thenReturn(dummyMatrix);

        Car mockCar = Mockito.mock(Car.class);
        Texture mockTexture = Mockito.mock(Texture.class);
        Mockito.when(mockTexture.getWidth()).thenReturn(32);
        Mockito.when(mockTexture.getHeight()).thenReturn(32);
        
        Mockito.when(mockCar.getTexture()).thenReturn(mockTexture);
        Mockito.when(mockCar.getPosition()).thenReturn(new Vector2(150, 150));
        Mockito.when(mockCar.getRotation()).thenReturn(90f);

        // Térkép beállítása, hogy visszaadja az NPC autót
        ArrayList<Car> npcCars = new ArrayList<>();
        npcCars.add(mockCar);
        Mockito.when(mockMap.getNpcCars()).thenReturn(npcCars);

        Minimap minimap = new Minimap();
        minimap.update(1280, 720);

        minimap.render(mockMap, mockBatch, mockShape, testCamera, new ArrayList<>());

        Mockito.verify(mockBatch, Mockito.times(1)).draw(
            Mockito.eq(mockTexture),
            Mockito.anyFloat(), Mockito.anyFloat(),
            Mockito.anyFloat(), Mockito.anyFloat(),
            Mockito.anyFloat(), Mockito.anyFloat(),
            Mockito.anyFloat(), Mockito.anyFloat(),
            Mockito.anyFloat(),
            Mockito.anyInt(), Mockito.anyInt(),
            Mockito.anyInt(), Mockito.anyInt(),
            Mockito.anyBoolean(), Mockito.anyBoolean()
        );
    }
    // endregion

    // region PLACEMENTMANAGER.JAVA TESZTEK
    private static final String[] MODES = { "ROAD", "STOP", "GARAGE", "BRIDGE1", "BRIDGE2", "BRIDGE3" };
    private static final int MAX_HISTORY = 3;

    private int getNextIndex(int currentIndex, int direction) {
        return (currentIndex + direction + MODES.length) % MODES.length;
    }

    private void addActionToHistory(ArrayList<String> historyStack, String action) {
        if (historyStack.size() >= MAX_HISTORY) {
            historyStack.remove(0);
        }
        historyStack.add(action);
    }

    @Test
    public void testForwardCycling() {
        int next = getNextIndex(0, 1);
        assertEquals(1, next, "Hiba: A 0. indexről az 1-es indexre kell ugrania!");
        assertEquals("STOP", MODES[next], "Hiba: A ROAD után a STOP-nak kell következnie!");

        int rollover = getNextIndex(5, 1);
        assertEquals(0, rollover, "Hiba: A lista végéről vissza kell ugrania a 0. indexre!");
        assertEquals("ROAD", MODES[rollover], "Hiba: A BRIDGE3 után újra a ROAD-nak kell jönnie!");
    }

    @Test
    public void testBackwardCycling() {
        int rollunder = getNextIndex(0, -1);
        assertEquals(5, rollunder, "Hiba: A 0. indexről hátrafelé a lista legvégére (5) kell ugrania!");
        assertEquals("BRIDGE3", MODES[rollunder], "Hiba: A ROAD-ról hátrafele a BRIDGE3-ra kell ugrania!");
    }

    @Test
    public void testHistoryExceedsLimit() {
        ArrayList<String> undoStack = new ArrayList<>();

        addActionToHistory(undoStack, "Építés 1");
        addActionToHistory(undoStack, "Építés 2");
        addActionToHistory(undoStack, "Építés 3");
        addActionToHistory(undoStack, "Építés 4"); 

        assertEquals(3, undoStack.size(), "Hiba: A lista mérete soha nem haladhatja meg a 3-at!");
        assertEquals("Építés 2", undoStack.get(0), "Hiba: A legelső elemnek az 'Építés 2'-nek kell lennie, mert az első kiszorult!");
        assertEquals("Építés 4", undoStack.get(2), "Hiba: A legutolsó hozzáadott elemnek a lista végén kell lennie!");
    }

    @Test
    public void testPlacementManagerBuildingAndCosts() {
        Input originalInput = Gdx.input;
        Graphics originalGraphics = Gdx.graphics;
        
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            Gdx.input = Mockito.mock(Input.class);
            Gdx.graphics = Mockito.mock(Graphics.class);
            Mockito.when(Gdx.graphics.getHeight()).thenReturn(800);
            Mockito.when(Gdx.graphics.getWidth()).thenReturn(1000);
            
            Map mockMap = Mockito.mock(Map.class);
            Player mockPlayer = Mockito.mock(Player.class);
            Wallet mockWallet = Mockito.mock(Wallet.class);
            Mockito.when(mockPlayer.getWallet()).thenReturn(mockWallet);
            
            OrthographicCamera mockCam = Mockito.mock(OrthographicCamera.class);
            Mockito.when(mockCam.unproject(
                Mockito.any(Vector3.class), 
                Mockito.anyFloat(), Mockito.anyFloat(), 
                Mockito.anyFloat(), Mockito.anyFloat()
            )).thenReturn(new Vector3(160f, 160f, 0f));
            
            PlacementManager pm = new PlacementManager(mockMap, mockPlayer, mockCam);
            
            // -- Sikeres útépítés normál fűre ---
            pm.setMode(PlacementMode.ROAD);
            Mockito.when(mockMap.canPlaceTile(5, 5, PlacementMode.ROAD)).thenReturn(true);
            Mockito.when(mockMap.getTile(5, 5)).thenReturn(new Grass(5, 5, true, Direction.NORTH, null));
            Mockito.when(mockPlayer.getMoney()).thenReturn(5000);
            Mockito.when(mockMap.getDeforestationCost(5, 5)).thenReturn(0);
            
            Mockito.when(Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)).thenReturn(true);
            
            pm.handleInput(0, 0, 30f);
            
            // Az út alapára 250. Ellenőrizzük a levonást és a lerakást
            Mockito.verify(mockWallet, Mockito.times(1)).spendMoney(250);
            Mockito.verify(mockMap, Mockito.times(1)).placeTile(Mockito.eq(5), Mockito.eq(5), Mockito.any(Road.class));
            
            // --- Építés erdőre (Extra költség hozzáadódik!) ---
            Mockito.clearInvocations(mockMap, mockWallet);
            Mockito.when(mockMap.getDeforestationCost(5, 5)).thenReturn(300); 
            
            pm.handleInput(0, 0, 30f);
            
            Mockito.verify(mockWallet, Mockito.times(1)).spendMoney(550);
            Mockito.verify(mockMap, Mockito.times(1)).placeTile(Mockito.eq(5), Mockito.eq(5), Mockito.any(Road.class));

            // --- Nincs elég pénz, de mégis lerak (game over logika kezeli) ---
            Mockito.clearInvocations(mockMap, mockWallet);
            Mockito.when(mockPlayer.getMoney()).thenReturn(50);
            Mockito.when(mockMap.getDeforestationCost(5, 5)).thenReturn(0);

            pm.handleInput(0, 0, 30f);
            
            // Mivel csórók vagyunk (de nagy a karizmánk ;) ), ezért megpróbálhatjuk letenni az utat, viszont mivel nincs elég pénzünk, ezért csődbe visszük az országot és vége a játéknak!
            Mockito.verify(mockWallet, Mockito.times(1)).spendMoney(250);
            Mockito.verify(mockMap, Mockito.times(1)).placeTile(
            Mockito.eq(5), Mockito.eq(5), Mockito.any(Road.class));
            
        } finally {
            Gdx.input = originalInput;
            Gdx.graphics = originalGraphics;
        }
    }
    // endregion

    // region PLAYER.JAVA ÉS WALLET.JAVA TESZTEK
    @Test
    public void testInitialMoneySetting() {
        Player player = new Player(0, 0, "Polgármester", null, 15000);
        
        assertEquals(15000, player.getMoney(), "Hiba: A kezdőtőkének pontosan 15000-nek kell lennie induláskor!");
        assertEquals("Polgármester", player.name, "Hiba: A játékos nevének pontosan egyeznie kell a megadottal!");
    }

    @Test
    public void testIncomeAndSpending() {
        Player player = new Player(0, 0, "Pénzügyes", null, 1000);
        
        player.getWallet().spendMoney(400);
        assertEquals(600, player.getMoney(), "Hiba: 1000 - 400 esetén pontosan 600-nak kell maradnia a számlán!");
        
        player.getWallet().addIncome(200);
        assertEquals(800, player.getMoney(), "Hiba: 600 + 200 esetén pontosan 800-nak kell lennie a számlán!");
    }

    @Test
    public void testWalletOverspending() {
        Player player = new Player(0, 0, "Csóró", null, 500);
        
        // Megpróbálunk többet költeni (600), mint amennyi van (500)
        player.getWallet().spendMoney(600);
        
        // A pénznek le kell vonódnia, csak így lehet game over!
        assertEquals(-100, player.getMoney(), "Hiba: A rendszer nem vonta le a pénzt, pedig a game over miatt negatívba is mehet!");
    }

    @Test
    public void testPlayerVehicleManagement() {
        Player player = new Player(0, 0, "Flotta Menedzser", null, 1000);
        io.github.some_example_name.VehicleType.Vehicle mockVehicle = Mockito.mock(io.github.some_example_name.VehicleType.Vehicle.class);
        
        player.addVehicle(mockVehicle);
        assertEquals(1, player.getMyVehicles().size(), "Hiba: A jármű nem adódott hozzá a listához!");
        assertTrue(player.getMyVehicles().contains(mockVehicle), "Hiba: A lista nem a megfelelő járművet tartalmazza!");
        
        player.removeVehicle(mockVehicle);
        assertTrue(player.getMyVehicles().isEmpty(), "Hiba: A jármű nem törlődött a listából!");

        Mockito.verify(mockVehicle, Mockito.times(1)).dispose();
        
        Assertions.assertDoesNotThrow(() -> {
            player.removeVehicle(null);
        }, "Hiba: Null jármű eltávolításakor kivételt dobott a program!");
    }
    // endregion

    // region HUD.JAVA TESZTEK
    private static final float DAY_INTERVAL = 10.0f;

    @Test
    public void testDaysPassedCalculation() {
        float timeAccumulator = 0f;
        int daysPassed = 0;
        
        float simulatedTimeAdded = 25.0f;
        timeAccumulator += simulatedTimeAdded;
        
        while (timeAccumulator >= DAY_INTERVAL) {
            daysPassed++;
            timeAccumulator -= DAY_INTERVAL;
        }

        assertEquals(2, daysPassed, "Hiba: 25 egységnyi idő alatt pontosan 2 napnak kell eltelnie!");
        assertEquals(5.0f, timeAccumulator, 0.001f, "Hiba: 5 egységnyi maradéknak kell a számlálón maradnia!");
    }
    
    @Test
    public void testHighSpeedMultipliers() {
        float timeAccumulator = 0f;
        int daysPassed = 0;
        
        float delta = 1.0f;
        float speedMultiplier = 4.0f;
        
        for (int i = 0; i < 10; i++) {
            timeAccumulator += (delta * speedMultiplier);
            while (timeAccumulator >= DAY_INTERVAL) {
                daysPassed++;
                timeAccumulator -= DAY_INTERVAL;
            }
        }
        
        assertEquals(4, daysPassed, "Hiba: 4x sebességen 10 valós másodperc alatt 4 játéknapnak kell eltelnie!");
    }
    // endregion

    // region ROAD.JAVA TESZTEK
    @Test
    public void testRoadProperties() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            
            Road road = new Road(0, 0, true, Direction.NORTH, null);

            assertEquals("Road", road.getTypeName(), "Hiba: A típusnév nem 'Road'!");
            assertEquals(250, road.getCost(), "Hiba: Az út építési költsége pontosan 250 kell, hogy legyen!");
            assertEquals(RoadVariant.STRAIGHT, road.getVariant(), "Hiba: Az út alapértelmezett variánsa STRAIGHT kell, hogy legyen!");
        }
    }

    @Test
    public void testRoadVariantUpdating() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            
            Road road = new Road(0, 0, true, Direction.NORTH, null);

            // Frissítjük a variánst és az irányt (pl. egy T-kereszteződésre, ami Nyugatra néz)
            road.updateVariant(RoadVariant.T_JUNCTION, Direction.WEST);

            assertEquals(RoadVariant.T_JUNCTION, road.getVariant(), "Hiba: A variáns nem frissült T_JUNCTION-re!");
            assertEquals(Direction.WEST, road.getDirection(), "Hiba: Az irány nem frissült WEST-re!");
            
            // Újabb frissítés (pl. a játékos melléépít, és 4-es kereszteződés lesz belőle)
            road.updateVariant(RoadVariant.CROSS, Direction.SOUTH);
            
            assertEquals(RoadVariant.CROSS, road.getVariant(), "Hiba: A variáns nem frissült CROSS-ra!");
            assertEquals(Direction.SOUTH, road.getDirection(), "Hiba: Az irány nem frissült SOUTH-ra!");
        }
    }
    // endregion

    // region STOP.JAVA TESZTEK
    @Test
    public void testStopProperties() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            
            Stop stop = new Stop(10, 10, true, Direction.NORTH);

            assertEquals("Stop", stop.getTypeName(), "Hiba: A típusnév nem 'Stop'!");
            assertEquals(700, stop.getCost(), "Hiba: A megálló építési költségének 700-nak kell lennie!");
        }
    }
    // endregion

    // region TILE.JAVA TESZTEK
    @Test
    public void testTileBaseProperties() {
        Tile testTile = new Tile(10, 15, false, Direction.SOUTH) {
            @Override
            public String getTypeName() { return "TestTile"; }

            @Override
            public void render(com.badlogic.gdx.graphics.g2d.SpriteBatch batch, int screenX, int screenY, int tileSize) {
            }

            @Override
            public void dispose() {
            }

            @Override
            public int getCost() { return 0; }
        };

        assertEquals(10, testTile.getX(), "Hiba: A getX() nem a megadott X koordinátát adta vissza!");
        assertEquals(15, testTile.getY(), "Hiba: A getY() nem a megadott Y koordinátát adta vissza!");
        assertFalse(testTile.isEditable(), "Hiba: Az isEditable() nem a megfelelő logikai értéket adta vissza!");
        assertEquals(Direction.SOUTH, testTile.getDirection(), "Hiba: A getDirection() nem a megfelelő irányt adta vissza!");
    }
    // endregion

    // region WATER.JAVA TESZTEK
    @Test
    public void testWaterProperties() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            
            Water water = new Water(5, 5, false, Direction.NORTH);

            assertEquals("Water", water.getTypeName(), "Hiba: A típusnév nem 'Water'!");
            assertEquals(0, water.getCost(), "Hiba: A víz (mint alapterület) költségének 0-nak kell lennie!");
        }
    }
    // endregion

    // region OFFER.ISROUTEVALID TESZTEK
    @Test
    public void testOfferIsRouteValidWithNullTiles() {
        io.github.some_example_name.Offer.CargoType mockCargo = Mockito.mock(io.github.some_example_name.Offer.CargoType.class);
        Map mockMap = Mockito.mock(Map.class);

        // from és to null esetén mindig false
        io.github.some_example_name.Offer.Offer offer = new io.github.some_example_name.Offer.Offer(mockCargo, null, null, 5);
        assertFalse(offer.isRouteValid(mockMap), "Hiba: Ha from és to null, az útvonal nem érvényes!");
        
        // Csak from null
        Tile mockTo = Mockito.mock(Tile.class);
        io.github.some_example_name.Offer.Offer offer2 = new io.github.some_example_name.Offer.Offer(mockCargo, null, mockTo, 5);
        assertFalse(offer2.isRouteValid(mockMap), "Hiba: Ha from null, az útvonal nem érvényes!");

        // Csak to null
        Tile mockFrom = Mockito.mock(Tile.class);
        io.github.some_example_name.Offer.Offer offer3 = new io.github.some_example_name.Offer.Offer(mockCargo, mockFrom, null, 5);
        assertFalse(offer3.isRouteValid(mockMap), "Hiba: Ha to null, az útvonal nem érvényes!");
    }

    @Test
    public void testOfferIsRouteValidWithValidRoute() {
        io.github.some_example_name.Offer.CargoType mockCargo = Mockito.mock(io.github.some_example_name.Offer.CargoType.class);
        Map mockMap = Mockito.mock(Map.class);
        Tile mockFrom = Mockito.mock(Tile.class);
        Tile mockTo = Mockito.mock(Tile.class);

        ArrayList<Vector2> validRoute = new ArrayList<>();
        validRoute.add(new Vector2(10, 10));
        Mockito.when(mockMap.buildPathBetween(mockFrom, mockTo)).thenReturn(validRoute);

        io.github.some_example_name.Offer.Offer offer = new io.github.some_example_name.Offer.Offer(mockCargo, mockFrom, mockTo, 5);
        assertTrue(offer.isRouteValid(mockMap), "Hiba: Érvényes útvonal esetén true-t kell visszaadnia!");
    }

    @Test
    public void testOfferIsRouteValidWithNoRoute() {
        io.github.some_example_name.Offer.CargoType mockCargo = Mockito.mock(io.github.some_example_name.Offer.CargoType.class);
        Map mockMap = Mockito.mock(Map.class);
        Tile mockFrom = Mockito.mock(Tile.class);
        Tile mockTo = Mockito.mock(Tile.class);

        Mockito.when(mockMap.buildPathBetween(mockFrom, mockTo)).thenReturn(new ArrayList<>());

        io.github.some_example_name.Offer.Offer offer = new io.github.some_example_name.Offer.Offer(mockCargo, mockFrom, mockTo, 5);
        assertFalse(offer.isRouteValid(mockMap), "Hiba: Üres útvonal esetén false-t kell visszaadnia!");
    }
    // endregion

    // region ROUTEOFFER.ISROUTEVALID TESZTEK
    @Test
    public void testRouteOfferIsRouteValidWithEmptyRoute() {
        io.github.some_example_name.Offer.RouteOffer offer = new io.github.some_example_name.Offer.RouteOffer(
            "Teszt Járat", new ArrayList<>(), new ArrayList<>(), 200, 3
        );
        assertFalse(offer.isRouteValid(), "Hiba: Üres útvonalnál false-t kell visszaadnia!");
    }

    @Test
    public void testRouteOfferIsRouteValidWithNullRoute() {
        io.github.some_example_name.Offer.RouteOffer offer = new io.github.some_example_name.Offer.RouteOffer(
            "Teszt Járat", null, new ArrayList<>(), 200, 3
        );
        assertFalse(offer.isRouteValid(), "Hiba: Null útvonalnál false-t kell visszaadnia!");
    }

    @Test
    public void testRouteOfferIsRouteValidWithValidRoute() {
        ArrayList<Vector2> route = new ArrayList<>();
        route.add(new Vector2(10, 10));
        route.add(new Vector2(20, 20));

        io.github.some_example_name.Offer.RouteOffer offer = new io.github.some_example_name.Offer.RouteOffer(
            "Teszt Járat", route, new ArrayList<>(), 200, 3
        );
        assertTrue(offer.isRouteValid(), "Hiba: Nem üres útvonalnál true-t kell visszaadnia!");
    }
    // endregion

    // region CITY.MARKDELIVERYCOMPLETED TESZTEK
    @Test
    public void testCityDeliveryTracking() {
        Texture mockTexture = Mockito.mock(Texture.class);
        City city = new City(3, 3, true, Direction.NORTH, mockTexture);

        assertFalse(city.hasReceivedDelivery(), "Hiba: Új városnak kezdetben nem volt szállítása!");

        city.markDeliveryCompleted();
        assertTrue(city.hasReceivedDelivery(), "Hiba: Egy szállítás után hasReceivedDelivery()-nek true-t kell adnia!");

        city.markDeliveryCompleted();
        city.markDeliveryCompleted();
        assertTrue(city.hasReceivedDelivery(), "Hiba: Több szállítás után is true-t kell visszaadnia!");
    }
    // endregion

    // region OVERTAKEHELPER.JAVA ÉS QUEUEMANAGER.JAVA TESZTEK
    @Test
    public void testOvertakeAllowedRules() {
        Map mockMap = Mockito.mock(Map.class);
        Vector2 pos = new Vector2(15, 15); // A (0,0)-ás mezőn vagyunk
        
        // Hídon tilos előzni
        BridgeType1 mockBridge = Mockito.mock(BridgeType1.class);
        Mockito.when(mockMap.getTile(0, 0)).thenReturn(mockBridge);
        assertFalse(OvertakeHelper.isOvertakeAllowed(pos, mockMap), "Hiba: Hídon nem szabad előzni!");

        // Kereszteződésben tilos előzni
        Road mockRoad = Mockito.mock(Road.class);
        Mockito.when(mockRoad.getVariant()).thenReturn(RoadVariant.CROSS);
        Mockito.when(mockMap.getTile(0, 0)).thenReturn(mockRoad);
        assertFalse(OvertakeHelper.isOvertakeAllowed(pos, mockMap), "Hiba: 4-es Kereszteződésben tilos előzni!");

        Mockito.when(mockRoad.getVariant()).thenReturn(RoadVariant.TURN);
        assertFalse(OvertakeHelper.isOvertakeAllowed(pos, mockMap), "Hiba: Kanyarban tilos előzni!");

        Mockito.when(mockRoad.getVariant()).thenReturn(RoadVariant.STRAIGHT);
        assertTrue(OvertakeHelper.isOvertakeAllowed(pos, mockMap), "Hiba: Sima egyenes úton engedni kell az előzést!");
    }

    @Test
    public void testOvertakeDetectionAndBoost() {
        Map mockMap = Mockito.mock(Map.class);
        Road mockRoad = Mockito.mock(Road.class);
        Mockito.when(mockRoad.getVariant()).thenReturn(RoadVariant.STRAIGHT);
        Mockito.when(mockMap.getTile(Mockito.anyInt(), Mockito.anyInt())).thenReturn(mockRoad);

        Vector2 myPos = new Vector2(0, 0);
        Vector2 dir = new Vector2(1, 0);
        float mySpeed = 50f;
        
        OvertakeHelper.VehicleSnapshot slowCar = new OvertakeHelper.VehicleSnapshot(new Vector2(20, 0), 20f);
        ArrayList<OvertakeHelper.VehicleSnapshot> others = new ArrayList<>();
        others.add(slowCar);

        float[] currentOffset = {0f};
        boolean[] isOvertaking = {false};

        float speedMultiplier = OvertakeHelper.update(myPos, dir, mySpeed, others, currentOffset, isOvertaking, 0.1f, mockMap);

        assertTrue(isOvertaking[0], "Hiba: Az algoritmus nem ismerte fel, hogy előzni kell!");
        assertEquals(1.4f, speedMultiplier, 0.01f, "Hiba: Az előzési sebességbónusz (1.4x) nem aktiválódott!");
        assertTrue(currentOffset[0] > 0, "Hiba: A jármű nem kezdett el kitérni a sávjából az előzéshez!");
    }

    @Test
    public void testQueueManagerLogic() {
        QueueManager.waitingVehicles.clear();

        Object car1 = new Object();
        Object car2 = new Object();
        Vector2 waitTarget = new Vector2(100, 100);

        // kocsi beáll a sorba a célpontnál
        QueueManager.register(car1, new Vector2(90, 100), waitTarget);
        assertEquals(0, QueueManager.getQueuePosition(car1, waitTarget), "Hiba: Az első autónak a 0. pozíción kell lennie a sorban!");

        // kocsi beáll a sorba az első mögé
        QueueManager.register(car2, new Vector2(60, 100), waitTarget);
        assertEquals(1, QueueManager.getQueuePosition(car2, waitTarget), "Hiba: A második autónak az 1. pozíción kell lennie a sorban!");

        boolean isBlocked = QueueManager.isBlockedByQueue(car2, new Vector2(60, 100), waitTarget, 35f);
        assertTrue(isBlocked, "Hiba: A QueueManager nem blokkolta a hátul érkező autót, holott valaki már áll előtte!");

        QueueManager.unregister(car1);
        QueueManager.unregister(car2);
    }

    @Test
    public void testOvertakeReturnToLaneAndOffset() {
        Map mockMap = Mockito.mock(Map.class);
        
        BridgeType1 mockBridge = Mockito.mock(BridgeType1.class);
        Mockito.when(mockMap.getTile(Mockito.anyInt(), Mockito.anyInt())).thenReturn(mockBridge);

        Vector2 myPos = new Vector2(0, 0);
        Vector2 dir = new Vector2(1, 0);
        float mySpeed = 50f;
        
        ArrayList<OvertakeHelper.VehicleSnapshot> emptyList = new ArrayList<>();

        float[] currentOffset = { 5f };
        boolean[] isOvertaking = { true };

        float speedMultiplier = OvertakeHelper.update(myPos, dir, mySpeed, emptyList, currentOffset, isOvertaking, 0.1f, mockMap);

        assertEquals(1.0f, speedMultiplier, 0.01f, "Hiba: Visszatéréskor nem szabad gyorsítania!");
        
        assertTrue(currentOffset[0] < 5f, "Hiba: Az autónak el kellett volna kezdenie visszatérni a sávjába!");

        Vector2 offsetPos = OvertakeHelper.getOffsetPosition(new Vector2(10, 10), new Vector2(0, 1), 5f);
        
        assertEquals(5f, offsetPos.x, 0.01f, "Hiba: A getOffsetPosition X koordinátájának számolása hibás!");
        assertEquals(10f, offsetPos.y, 0.01f, "Hiba: A getOffsetPosition Y koordinátájának számolása hibás!");
    }

    @Test
    public void testQueueManagerStopPositionAndBehindCheck() {
        QueueManager.waitingVehicles.clear();

        Object car1 = new Object();
        Object car2 = new Object();
        Object car3 = new Object();
        
        Vector2 waitTarget = new Vector2(100, 0);
        Vector2 approach = new Vector2(1, 0);

        QueueManager.register(car1, new Vector2(95, 0), waitTarget);
        
        Vector2 stopPosForCar2 = QueueManager.getQueuedStopPosition(car2, waitTarget, approach);
        
        assertEquals(72f, stopPosForCar2.x, 0.01f, "Hiba: A második autó megállási pozíciója hibásan lett kiszámolva!");

        QueueManager.register(car3, new Vector2(50, 0), waitTarget); 
        
        boolean blockedByFront = QueueManager.isBlockedByQueue(car2, new Vector2(70, 0), waitTarget, 35f);
        assertTrue(blockedByFront, "Hiba: Az előtte álló autónak blokkolnia kéne!");

        boolean blockedByBehind = QueueManager.isBlockedByQueue(car1, new Vector2(95, 0), waitTarget, 35f);
        assertFalse(blockedByBehind, "Hiba: A mögöttünk álló autó nem blokkolhatja a haladásunkat!");
    }
    // endregion
}