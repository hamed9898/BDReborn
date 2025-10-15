package com.aylino.calculator

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.aylino.calculator.databinding.ActivityMeasureBinding
import com.google.ar.sceneform.AnchorNode
import com.google.ar.sceneform.math.Vector3
import com.google.ar.sceneform.rendering.Color
import com.google.ar.sceneform.rendering.MaterialFactory
import com.google.ar.sceneform.rendering.Renderable
import com.google.ar.sceneform.rendering.ShapeFactory
import com.google.ar.sceneform.ux.ArFragment
import com.google.ar.sceneform.ux.TransformableNode

class MeasureActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMeasureBinding
    private lateinit var arFragment: ArFragment
    private val measurementPoints = mutableListOf<AnchorNode>()
    private var sphereRenderable: Renderable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMeasureBinding.inflate(layoutInflater)
        setContentView(binding.root)

        arFragment = supportFragmentManager.findFragmentById(R.id.arFragment) as ArFragment

        // Create a small, colored sphere to use as a marker
        createMarkerRenderable()

        arFragment.setOnTapArPlaneListener { hitResult, _, _ ->
            if (sphereRenderable == null) {
                return@setOnTapArPlaneListener
            }

            // If two points are already placed, clear them to start a new measurement.
            if (measurementPoints.size == 2) {
                clearMeasurement()
            }

            // Create an anchor at the tapped location
            val anchorNode = AnchorNode(hitResult.createAnchor())
            anchorNode.setParent(arFragment.arSceneView.scene)
            measurementPoints.add(anchorNode)

            // Add a visual marker to the anchor
            val markerNode = TransformableNode(arFragment.transformationSystem)
            markerNode.setParent(anchorNode)
            markerNode.renderable = sphereRenderable
            markerNode.select()


            if (measurementPoints.size == 2) {
                calculateAndDisplayDistance()
            }
        }
    }

    private fun createMarkerRenderable() {
        MaterialFactory.makeOpaqueWithColor(this, Color(android.graphics.Color.RED))
            .thenAccept { material ->
                sphereRenderable = ShapeFactory.makeSphere(0.02f, Vector3(0.0f, 0.0f, 0.0f), material)
            }
            .exceptionally {
                Toast.makeText(this, "Could not create marker", Toast.LENGTH_LONG).show()
                return@exceptionally null
            }
    }

    private fun calculateAndDisplayDistance() {
        if (measurementPoints.size < 2) return

        val point1 = measurementPoints[0].worldPosition
        val point2 = measurementPoints[1].worldPosition

        val distanceInMeters = Vector3.subtract(point1, point2).length()
        val distanceInCentimeters = distanceInMeters * 100

        val distanceText = String.format("%.2f cm / %.2f m", distanceInCentimeters, distanceInMeters)
        binding.distanceTextView.text = distanceText
        binding.distanceTextView.visibility = View.VISIBLE
    }

    private fun clearMeasurement() {
        measurementPoints.forEach { it.anchor?.detach() }
        measurementPoints.forEach { it.setParent(null) }
        measurementPoints.clear()
        binding.distanceTextView.text = ""
        binding.distanceTextView.visibility = View.INVISIBLE
    }
}