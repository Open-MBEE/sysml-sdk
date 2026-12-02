package org.openmbee.sysml;

/** Base of every generated element class. A wrapper holds (model, handle);
 * identity is by the backend's stable element id, or by the handle where the backend's handles are
 * identity ({@link Backend#handlesAreIdentity()}). */
public abstract class El implements Element {
    private final Model model;
    private final String handle;

    protected El(Model model, String handle) {
        this.model = model;
        this.handle = handle;
    }

    @Override
    public final String $id() {
        return model.backend().elementId(handle);
    }

    @Override
    public final String $metaclass() {
        return model.backend().metaclass(handle);
    }

    @Override
    public final Model $model() {
        return model;
    }

    @Override
    public final Object $raw(String prop) {
        return model.backend().get(handle, prop);
    }

    /** The backend handle (= element id for payload backends). */
    public final String $handle() {
        return handle;
    }

    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof El other) || other.model != model) return false;
        return model.backend().handlesAreIdentity() ? other.handle.equals(handle) : other.$id().equals($id());
    }

    @Override
    public final int hashCode() {
        return model.backend().handlesAreIdentity() ? handle.hashCode() : $id().hashCode();
    }

    /** The element's metaclass and qualified name (else its id); an element the open edit creates, or one
     * a commit removed, says so instead of a name. */
    @Override
    public final String toString() {
        String label;
        try {
            Object qn = model.backend().get(handle, "qualifiedName");
            label = qn instanceof String s && !s.isEmpty() ? s : $id();
        } catch (PendingException e) {
            label = "(pending)";
        } catch (GoneException e) {
            label = "(gone)";
        }
        String mc;
        try {
            mc = $metaclass();
        } catch (GoneException e) {
            mc = "Element";
        }
        return "<" + mc + " " + label + ">";
    }
}
