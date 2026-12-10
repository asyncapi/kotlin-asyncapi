package com.asyncapi.kotlinasyncapi.context.annotation

import io.github.classgraph.ClassGraph
import kotlin.reflect.KClass

interface AnnotationScanner {
    fun scan(classLoader: ClassLoader? = null, scanPackage: String? = null, annotation: KClass<out Annotation>): List<KClass<*>>
}

class DefaultAnnotationScanner : AnnotationScanner {
    override fun scan(classLoader: ClassLoader?, scanPackage: String?, annotation: KClass<out Annotation>): List<KClass<*>> {
        val loader = classLoader ?: Thread.currentThread().contextClassLoader

        return ClassGraph()
            .enableClassInfo()
            .enableAnnotationInfo()
            .enableClasspath()
            .enableNonSystemModules()
            .apply {
                if (classLoader != null) {
                    enableClassLoaders(classLoader)
                }
                if (scanPackage != null) {
                    acceptPackages(scanPackage)
                }
            }
            .scan()
            .use { scanResult ->
                scanResult.getClassesWithAnnotation(annotation.java).standardClasses.map {
                    Class.forName(it.name, false, loader).kotlin
                }
            }
    }
}
