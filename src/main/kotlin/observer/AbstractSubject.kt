package observer

/**
 * Reusable base implementation of [Subject]. Concrete subjects (the sensors) extend this and
 * simply call [notifyObservers] when their value changes.
 *
 * NOTE (assignment): in the student starter these three methods are left as TODOs — this is the
 * heart of the Observer pattern the students implement. This file is the reference implementation.
 */
abstract class AbstractSubject<T> : Subject<T> {
    private val observers = mutableListOf<Observer<T>>()

    override fun subscribe(observer: Observer<T>) {
        if (observer !in observers) observers.add(observer)
    }

    override fun unsubscribe(observer: Observer<T>) {
        observers.remove(observer)
    }

    override fun notifyObservers(value: T) {
        // iterate a copy so an observer may unsubscribe itself during notification
        observers.toList().forEach { it.onUpdate(value) }
    }
}
