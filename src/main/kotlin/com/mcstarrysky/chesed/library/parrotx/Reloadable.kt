@file:Suppress("PackageDirectoryMismatch")

package com.mcstarrysky.chesed.util.inject

import com.google.common.collect.HashMultimap
import com.google.common.collect.Multimap
import taboolib.common.LifeCycle
import taboolib.common.inject.ClassVisitor
import taboolib.common.platform.Awake
import taboolib.common.platform.function.warning
import taboolib.common.util.t
import taboolib.library.reflex.ClassField
import taboolib.library.reflex.ClassMethod
import taboolib.library.reflex.ReflexClass
import taboolib.module.configuration.Configuration
import java.util.function.Consumer

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
annotation class Reloadable

@Awake
@Suppress("unused")
object Reloadables : ClassVisitor() {

    private val registered: Multimap<Any, Consumer<Any>> = HashMultimap.create()

    override fun getLifeCycle(): LifeCycle = LifeCycle.LOAD

    override fun visit(method: ClassMethod, owner: ReflexClass) {
        if (method.isAnnotationPresent(Reloadable::class.java)) {
            registered.put(findInstance(owner) ?: return) { method.invoke(it) }
        }
    }

    override fun visit(field: ClassField, owner: ReflexClass) {
        if (field.isAnnotationPresent(Reloadable::class.java)) {
            val ins = findInstance(owner) ?: return
            val type = field.fieldType
            when {
                Configuration::class.java.isAssignableFrom(type) ->
                    registered.put(ins) { (field.get(it) as? Configuration)?.reload() }
                else -> warning("""
                    未指定的可重载的字段类型: ${type.canonicalName}
                    Unknown reloadable field type: ${type.canonicalName}
                """.t())
            }
        }
    }

    fun execute() {
        registered.asMap().forEach { (instance, methods) ->
            methods.forEach {
                it.accept(instance)
            }
        }
    }
}