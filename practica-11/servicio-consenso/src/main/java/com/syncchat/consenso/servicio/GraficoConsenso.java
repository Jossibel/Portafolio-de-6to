package com.syncchat.consenso.servicio;

import com.syncchat.consenso.modelo.FilaComparacion;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

// Grafico de barras con JFreeChart: % de rondas con consenso segun los nodos bizantinos
public class GraficoConsenso {

    public static byte[] crear(List<FilaComparacion> filas) throws IOException {
        DefaultCategoryDataset datos = new DefaultCategoryDataset();
        for (FilaComparacion f : filas) {
            datos.addValue(f.porcentajeConsenso(), "N = " + f.nodos(), "f = " + f.bizantinos());
        }
        JFreeChart grafico = ChartFactory.createBarChart(
                "Rondas con consenso segun nodos bizantinos",
                "Nodos bizantinos (f)",
                "% de rondas con consenso",
                datos, PlotOrientation.VERTICAL, true, true, false);

        CategoryPlot plot = grafico.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        plot.getRangeAxis().setRange(0, 105);
        BarRenderer barras = (BarRenderer) plot.getRenderer();
        barras.setSeriesPaint(0, new Color(91, 75, 224));
        barras.setSeriesPaint(1, new Color(242, 112, 89));

        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        ChartUtils.writeChartAsPNG(salida, grafico, 800, 450);
        return salida.toByteArray();
    }
}
