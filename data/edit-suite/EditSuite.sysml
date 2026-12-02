package EditSuite {
    doc /* The model the edit suite changes: an element of every concrete metaclass that SysML writes. */

    private import ScalarValues::*;
    private import ScalarValues::Boolean;
    alias Text for String;

    comment Remark /* A comment of its own. */
    comment about Engine /* A comment about the engine. */
    rep Spoken language "natural" /* the suite's model */

    metadata def Tag {
        attribute level : Integer;
    }
    metadata Tag about Engine {
        level = 1;
    }

    #Tag def Plain;
    #Tag plain : Plain;

    library package Shelf {
        part def Stocked;
    }

    package Filtered {
        private import EditSuite::*;
        filter @Tag;
    }

    dependency Uses from Vehicle to Engine;

    attribute def Mass :> Real;
    attribute def Label {
        attribute text : String;
    }
    enum def Color {
        enum red;
        enum green;
    }

    item def Fuel;
    occurrence def Happening {
        event occurrence started;
    }
    individual occurrence def Once;
    occurrence happening : Happening;

    part def Person;
    part def Engine {
        attribute mass : Mass;
        attribute maxTorque : Real = 100.0;
        port fuelIn : FuelPort;
    }
    part def Vehicle {
        part engine : Engine[1];
        part wheels : Engine[0..*] ordered nonunique;
        attribute count : Integer = 4;
        attribute name : String = "car";
        attribute flag : Boolean = true;
        attribute color : Color;
        attribute big = *;
        attribute nothing = null;
        attribute sum = count + 1;
        attribute torque = engine.maxTorque;
        attribute second = (1, 2, 3)#(2);
        attribute larger = (1, 2, 3).?{in x : Integer; x > 1};
        attribute doubled = (1, 2, 3).{in x : Integer; x * 2};
        attribute computed = Twice(2.0);
        attribute made = new Label("made");
        attribute tags = engine.metadata;
        attribute engineRef = engine;
        derived constant attribute fixed : Integer = 3;
        abstract ref part passenger : Person;
        ref owner : Person;
        in attribute input : Real;
        out attribute output : Real;
        timeslice part phase : Engine;
        attribute fallback : Real default 1.0;
    }
    part def Truck :> Vehicle {
        part :>> engine;
        part spare :> engine;
        part engineOfCar ::> car.engine;
    }
    part car : Vehicle;
    part truck : Truck;

    port def FuelPort {
        in item fuel : Fuel;
    }
    part plugged {
        port supply : ~FuelPort;
        port demand : FuelPort;
    }

    connection def Link {
        end part a : Person;
        end part b : Person;
    }
    interface def Plug {
        end port source : FuelPort;
        end port sink : ~FuelPort;
    }
    allocation def Assign {
        end part giver : Person;
        end part taker : Person;
    }
    flow def FuelFlow;
    part system {
        part p1 : Person;
        part p2 : Person;
        part tank {
            out item fuel : Fuel;
        }
        part burner {
            in item fuel : Fuel;
        }
        port s : FuelPort;
        port d : ~FuelPort;
        connection link : Link connect p1 to p2;
        interface plug : Plug connect s to d;
        allocation allocated : Assign allocate p1 to p2;
        bind p1 = p2;
        first p1 then p2;
        flow feed : FuelFlow of Fuel from tank.fuel to burner.fuel;
        succession flow ordered of Fuel from tank.fuel to burner.fuel;
    }

    action def Drive {
        in item fuel : Fuel;
        attribute x : Integer;
        action begin;
        first begin then finish;
        action finish;
        accept signal : Fuel;
        send new Fuel() to driver;
        ref part driver : Person;
        assign x := 1;
        if x > 0 {
            perform begin;
        } else {
            perform finish;
        }
        while x < 3 {
            assign x := x + 1;
        }
        for i in (1, 2) {
            perform begin;
        }
        terminate;
        fork split;
        join together;
        merge rejoin;
        decide choice;
        perform action driven : Drive;
    }

    state def Machine {
        entry; then off;
        state off;
        state on {
            entry action warm;
            do action run;
            exit action cool;
        }
        attribute ready : Boolean;
        transition turnOn first off accept when ready if ready do action click then on;
        transition turnOff first on accept Fuel then off;
    }
    state def Panel parallel {
        state left;
        state right;
    }
    part withState {
        exhibit state machine : Machine;
    }

    calc def Twice {
        in x : Real;
        return : Real;
        x * 2
    }
    calc twice : Twice;
    constraint def Positive {
        in x : Real;
        x > 0
    }
    constraint positive : Positive;
    part checked {
        assert constraint holds { true }
        assert not constraint fails { false }
    }

    concern def Worry;
    concern worry : Worry;
    requirement def <'R1'> Range {
        subject vehicle : Vehicle;
        actor driver : Person;
        stakeholder owner : Person;
        assume constraint { true }
        require constraint { true }
        frame concern worry;
    }
    requirement range : Range;
    part satisfier {
        satisfy range by car;
    }

    case def Story {
        subject who : Person;
        objective goal;
    }
    case story : Story;
    analysis def Study;
    analysis study : Study;
    verification def Test {
        subject tested : Vehicle;
        objective proof {
            verify range;
        }
    }
    verification test : Test;
    use case def Travel;
    use case travel : Travel;
    use case def Trip {
        include use case travel;
    }

    rendering def AsText;
    rendering asText : AsText;
    viewpoint def Overview;
    viewpoint overview : Overview;
    view def Sheet {
        render asText;
    }
    view sheet : Sheet {
        expose EditSuite::*;
        expose EditSuite::car;
    }

    variation part def Choice {
        variant part one;
        variant part other;
    }

    // What the suite changes in place of the elements the rest of the model depends on: nothing refers here.
    package Spare {
        private import EditSuite::Shelf::*;
        private import EditSuite::Shelf::Stocked;
        alias Kept for EditSuite::Shelf::Stocked;
        part def Base {
            part held : EditSuite::Person;
        }
        part def Derived :> Base {
            part :>> held;
            part extra :> held;
            part pointed ::> held;
        }
        part classified : EditSuite::Person;
        part def Lone :> EditSuite::Person;
        port conjugated : ~EditSuite::FuelPort;
        comment /* changed by the suite */
    }
}
