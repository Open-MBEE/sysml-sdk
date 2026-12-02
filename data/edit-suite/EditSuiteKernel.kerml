package EditSuiteKernel {
    doc /* The model the edit suite changes: an element of every concrete metaclass that only KerML writes. */

    private import ScalarValues::*;

    metaclass Marker;

    type Thing;
    classifier Kind;
    datatype Amount;
    class Block;
    struct Frame;
    assoc Pairing {
        end feature left : Block;
        end feature right : Block;
    }
    assoc struct Bond {
        end feature one : Block;
        end feature other : Block;
    }
    behavior Run;
    function Double {
        in x : Real;
        return : Real;
        x * 2
    }
    predicate IsPositive {
        in x : Real;
        x > 0
    }
    interaction Exchange {
        end feature sender : Block;
        end feature receiver : Block;
    }

    class Machine {
        @Marker;
        feature source : Block {
            out feature level : Real;
        }
        feature target : Block {
            in feature level : Real;
        }
        step go : Run;
        expr sum { 1 + 1 }
        bool check { true }
        inv { true }
        connector link : Pairing from source to target;
        binding source = target;
        succession source then target;
        flow source.level to target.level;
        succession flow source.level to target.level;
    }

    class Narrow specializes Block disjoint from Frame;
    class Either unions Block, Frame;
    class Both intersects Block, Frame;
    class Without differences Block, Frame;

    // A relationship owning two elements: a feature chain at each end. Outside Spare, and before the
    // specialization the setter sweep changes, so that sweep's choices do not depend on it.
    package Chains {
        private import EditSuiteKernel::*;
        feature near : Holder;
        feature far : Holder;
        specialization Chained subtype near.held specializes far.held;
    }

    class Sub;
    specialization Spec subtype Sub specializes Block;
    class Mirror;
    conjugation Conj conjugate Mirror conjugates Block;

    feature forward : Block;
    feature backward : Block;
    inverting Inv inverse forward of backward;
    featuring Feat of forward by Block;

    class Holder {
        feature held : Block;
    }
    assoc Crossing {
        end feature near : Block crosses far.held;
        end feature far : Holder;
    }

    // What the suite changes in place of the elements the rest of the model depends on: nothing refers here.
    package Spare {
        private import EditSuiteKernel::*;
        class Base {
            feature held : Block;
        }
        class Derived specializes Base {
            feature redefines held;
            feature extra subsets held;
        }
        feature sorted : Block;
        class Lone specializes Block;
    }
}
