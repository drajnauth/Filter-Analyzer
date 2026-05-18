package application;



import java.beans.XMLDecoder;
import java.beans.XMLEncoder;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Observable;

import org.apache.commons.math3.fitting.GaussianCurveFitter;
import org.apache.commons.math3.fitting.PolynomialCurveFitter;
import org.apache.commons.math3.fitting.WeightedObservedPoints;

import javafx.beans.InvalidationListener;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.chart.Axis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MainScreenController {
	
	private static final int FREQSTART = 4912200;			
	private static final int FREQEND = 4918100;			
	private static final int FREQINC = 10;			
	
	@FXML Button singleShotButton;
	@FXML Button exitButton;
	@FXML Button sweepButton;
	@FXML Button designButton;
	@FXML Button optimizeButton;
	@FXML Button meshTuneButton;
	
	@FXML RadioButton plotZButton;
	@FXML RadioButton plotDBButton;
	@FXML RadioButton singleValueButton;

	@FXML RadioButton optimizeZButton;
	@FXML RadioButton optimizeCButton;
	@FXML RadioButton loopInfoButton;

	@FXML RadioButton chebyshevButton;
	@FXML RadioButton butterworthButton;
	@FXML RadioButton cohnButton;

	@FXML MenuItem newMenuOption;
	@FXML MenuItem openMenuOption;
	@FXML MenuItem saveMenuOption;
	@FXML MenuItem exitMenuOption;
	@FXML MenuItem aboutMenuOption;
	
	@FXML TextField c1Text;
	@FXML TextField c3Text;
	@FXML TextField c4Text;
	@FXML TextField c5Text;
	@FXML TextField c2Text;
	
	@FXML TextField y1CText;
	@FXML TextField y2CText;
	@FXML TextField y3CText;
	@FXML TextField y4CText;
	
	@FXML TextField y1LText;
	@FXML TextField y2LText;
	@FXML TextField y3LText;
	@FXML TextField y4LText;
	
	@FXML TextField y1RText;
	@FXML TextField y2RText;
	@FXML TextField y3RText;
	@FXML TextField y4RText;
	
	@FXML TextField y1CSText;
	@FXML TextField y2CSText;
	@FXML TextField y3CSText;
	@FXML TextField y4CSText;
	
	@FXML TextField startFreqText;
	@FXML TextField endFreqText;
	@FXML TextField incFreqText;
	@FXML TextField bandwidthText;

	@FXML TextField zinRealText;
	@FXML TextField zinImagText;
	@FXML TextField zoutRealText;
	@FXML TextField zoutImagText;
	@FXML CheckBox terminatedCheckBox;
	@FXML CheckBox printDataCheckBox;
	
	@FXML ImageView schematicImage;
	
	
	@FXML TextArea textArea;
	
	private Complex C1, C2, C3, C4, C5;
	private Complex Y1, Y2, Y3, Y4;
	private Complex ZIN, ZOUT;
	
	private Capacitor c1, c2, c3, c4, c5;
	private Crystal y1, y2, y3, y4;
	
	private Integer fStart, fEnd, fInc, fCentre;
	private double zinCentre, zoutCentre;
	private double dbCentre;
	private double centreFrequency, insertionLoss, bandwidth;
	private String filterType;
	
	private List<Double> dbList;
	private List<Double> dbFitList;
	private List<Complex> zinList;
	private List<Complex> zoutList;
	private List<Integer> freqList;
	
	private boolean proceed = false;
	private boolean terminated = false;
	
	private static double femto = 1e-15;
	private static double pico = 1e-12;
	private static double milla = 1e-3;
	
	SceneController sceneController = new SceneController();
	Notifications note = new Notifications();
	
	BandwidthData bwd;


    @FXML
    public void initialize() {
    	ResetParameters(null);
   	
    	Image img = new Image(getClass().getResourceAsStream("CrystalFilterSchematic.jpg")); 
    	schematicImage.setImage(img);
    	schematicImage.toFront();
    	schematicImage.setVisible(true);
    	
    	setListeners();
    	
     	
    }
    
    @FXML
    public void ResetParameters (ActionEvent event) {

    	singleShotButton.setDisable(true);
		terminatedCheckBox.setSelected(false);
		printDataCheckBox.setSelected(false);
		optimizeButton.setDisable(true);
		cohnButton.setSelected(true);

    	// Actual Data Set
		bandwidthText.setText("2500");
		bandwidth = 2500;

		startFreqText.clear();
    	endFreqText.clear();
    	incFreqText.clear();

    	c1Text.clear();
    	c3Text.clear();
    	c4Text.clear();
    	c5Text.clear();
    	c2Text.clear();

    	y1CText.clear();
    	y2CText.clear();
    	y3CText.clear();
    	y4CText.clear();
    	
    	y1LText.clear();
    	y2LText.clear();
    	y3LText.clear();
    	y4LText.clear();
    	
    	y1RText.clear();
    	y2RText.clear();
    	y3RText.clear();
    	y4RText.clear();
    	
    	y1CSText.clear();
    	y2CSText.clear();
    	y3CSText.clear();
    	y4CSText.clear();   	

    	zinRealText.clear(); 
    	zinImagText.clear(); 
    	zoutRealText.clear(); 
    	zoutImagText.clear(); 
    
    }

  
	@FXML 
	public void RadioButton (ActionEvent event) {
		if (singleValueButton.isSelected()) {
			sweepButton.setDisable(true);
			endFreqText.setDisable(true);
			incFreqText.setDisable(true);
			singleShotButton.setDisable(false);
			startFreqText.setDisable(false);
			optimizeButton.setDisable(true);

		} else {
			sweepButton.setDisable(false);
			endFreqText.setDisable(false);
			incFreqText.setDisable(false);
			startFreqText.setDisable(false);
			singleShotButton.setDisable(true);
			optimizeButton.setDisable(true);
			
			if (optimizeCButton.isSelected()) {
				if (!terminatedCheckBox.isSelected()) {
					textArea.appendText("Must enable termination and specify ZIN & ZOUT to optimize C\n");
					optimizeCButton.setSelected(false);
					plotDBButton.setSelected(true);
				} else {
					sweepButton.setDisable(true);
					optimizeButton.setDisable(false);
				}
			} else if (optimizeZButton.isSelected()) {
				if (!terminatedCheckBox.isSelected()) {
					textArea.appendText("Must enable termination to optimize Z. Z value ignored\n");
					optimizeZButton.setSelected(false);
					plotDBButton.setSelected(true);
				} else {
					sweepButton.setDisable(true);
					optimizeButton.setDisable(false);
				}
			} 

		}
		if (chebyshevButton.isSelected()) {
//			filterType = "Chebyshev0.1dB";
			cohnButton.setSelected(true);
			filterType = "Cohn";
			textArea.appendText("Only Cohn filters currently supported\n");
			
		} else if (butterworthButton.isSelected()) {
//			filterType = "Butterworth";
			cohnButton.setSelected(true);
			filterType = "Cohn";
			textArea.appendText("Only Cohn filters currently supported\n");
			
		} else if (cohnButton.isSelected()) {
			filterType = "Cohn";
			
		}
	}	
	
	
	@FXML 
	public void getTerminateImpedance (ActionEvent event) {
		terminated = false;
		
		if (terminatedCheckBox.isSelected()) {
			if (ZIN.abs() == 0.0) {
				textArea.appendText("Value for Zin cannot be zero\n");
				terminatedCheckBox.setSelected(false);
				return;
			} else if (ZOUT.abs() == 0.0) {
				textArea.appendText("Value for Zout cannot be zero\n");
				terminatedCheckBox.setSelected(false);
				return;
			} else {
				terminated = true;
			}
		} else {
			terminated = false;
			if ( (optimizeCButton.isSelected() || optimizeZButton.isSelected()) && ZIN.abs() != 0.0 && ZOUT.abs() != 0.0) {
				textArea.appendText("Cannot disable impedance when optimizing Z or C\n");
				terminatedCheckBox.setSelected(true);
				return;
			}
			
		}
		
	}

	private void setListeners () {
		ZOUT = new Complex(0, 0);
		ZIN = new Complex(0, 0);

  		bandwidthText.textProperty().addListener(new ChangeListener<String>() {
			@Override
			public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
				try {
					if (!bandwidthText.getText().isEmpty() && bandwidthText.getText().length() > 0) {
						bandwidth = Double.parseDouble(bandwidthText.getText().trim());
						if (bandwidth <= 300 || bandwidth > 3000) {
							textArea.appendText("Value for bandwidth must be between 300 to 3000 Hz\n");
							bandwidthText.setText("2500");
							bandwidth = 2500;
						} 
					} 				
				} catch (Exception e) {
					textArea.appendText("Improper value entered for Bandwidth: " + e.getMessage() + "\n");
					bandwidthText.clear();
				}
			
			}
    	});
		
		
	   		zinRealText.textProperty().addListener(new ChangeListener<String>() {
				@Override
				public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
					try {
//						ZIN.setReal(0);
						if (!zinRealText.getText().isEmpty() && zinRealText.getText().length() > 0) {
							ZIN.setReal(Double.parseDouble(zinRealText.getText().trim()));
							if (ZOUT.abs() == 0.0) {
								textArea.appendText("Value for Zin cannot be zero\n");
								zoutRealText.clear();
								terminatedCheckBox.setSelected(false);
							} 
						} 				
					} catch (Exception e) {
						textArea.appendText("Improper value entered for Zin: " + e.getMessage() + "\n");
						zinRealText.clear();
						terminatedCheckBox.setSelected(false);
					}
				
				}
	    	});
	   		// 
			zoutRealText.textProperty().addListener(new ChangeListener<String>() {
				@Override
				public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
					try {
//						ZOUT.setReal(0);
						if (!zoutRealText.getText().isEmpty() && zoutRealText.getText().length() > 0) {
							ZOUT.setReal(Double.parseDouble(zoutRealText.getText().trim()));
							if (ZOUT.abs() == 0.0) {
								textArea.appendText("Value for Zout cannot be zero\n");
								zoutRealText.clear();
								terminatedCheckBox.setSelected(false);
							} 
						} 				
					} catch (Exception e) {
						textArea.appendText("Improper value entered Zout: " + e.getMessage() +"\n");
						zoutRealText.clear();
						terminatedCheckBox.setSelected(false);
					}
				
				}
	    	});
			// 
			zinImagText.textProperty().addListener(new ChangeListener<String>() {
				@Override
				public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
					try {
//						ZIN.setImaginary(0);
						if (!zinImagText.getText().isEmpty() && zinImagText.getText().length() > 0) {
							ZIN.setImaginary(Double.parseDouble(zinImagText.getText().trim()));
							if (ZIN.abs() == 0.0) {
								textArea.appendText("Value for Zin cannot be zero\n");
								zinImagText.clear();
								terminatedCheckBox.setSelected(false);
							} 
						} 				
					} catch (Exception e) {
						textArea.appendText("Improper value entered for Zin: " + e.getMessage() + "\n");
						zinImagText.clear();
						terminatedCheckBox.setSelected(false);
					}
				
				}
	    	});


	   		// 	   	
			zoutImagText.textProperty().addListener(new ChangeListener<String>() {
				@Override
				public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
					try {
//						ZOUT.setImaginary(0);
						if (!zoutImagText.getText().isEmpty() && zoutImagText.getText().length() > 0) {
							ZOUT.setImaginary(Double.parseDouble(zoutImagText.getText().trim()));
						} 				
						if (ZOUT.abs() == 0.0) {
							textArea.appendText("Value for Zout cannot be zero\n");
							zoutImagText.clear();
							terminatedCheckBox.setSelected(false);
						} 
					} catch (Exception e) {
						textArea.appendText("Improper value entered for Zout: " + e.getMessage() + "\n");
						zoutImagText.clear();
						terminatedCheckBox.setSelected(false);
					}
				
				}
	    	});
			
	   	
	}
	
	@FXML 
	public void GenerateSweep (ActionEvent event) {

		Stage stage;
		Stage parentStage;

		
		proceed = true;
		
	    //populating the series with data. This also checks the data
		if (!loadCrystals()) {
			note.alert ("Inproper Values", "One or more of the crystal data values are incorrect");
			return;
		}
		if (!loadCapacitors()) {
			note.alert ("Inproper Data Values", "One or more of the capacitor data values are incorrect");
			return;
		}
		if (!loadFrequencies()) {
			note.alert ("Inproper Data Values", "One or more of the frequency data values are incorrect");
			return;
		}
		
		if (loopInfoButton.isSelected()) {
			GetResonantFrequencies();			
		}
		
		textArea.appendText("\n******** Sweep Frequencies ********\n");		
		
		
		stage = new Stage();
		parentStage = sceneController.getRootStage();
		
		stage.initModality(Modality.APPLICATION_MODAL);
		stage.initOwner(parentStage);			// Default JavaFx stage is the parent
		
        stage.setTitle("Filter Performance Plot");
        //defining the axes
        final NumberAxis xAxis = new NumberAxis();
        final NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Frequency (Hz)");
        xAxis.setAutoRanging(false);
        xAxis.setLowerBound(Integer.parseInt(startFreqText.getText().trim()));
        xAxis.setUpperBound(Integer.parseInt(endFreqText.getText().trim()));
        xAxis.setTickUnit( (Integer.parseInt(endFreqText.getText().trim().trim()) - Integer.parseInt(startFreqText.getText().trim().trim())) 
        						/ Integer.parseInt(incFreqText.getText().trim()));
        
        //creating the chart
        final LineChart<Number,Number> lineChart = new LineChart<Number,Number>(xAxis,yAxis);

        //defining a series
        XYChart.Series series = new XYChart.Series();
        XYChart.Series series2 = new XYChart.Series();

        if (plotZButton.isSelected()) {
            yAxis.setLabel("Impedance (Ohms)");
            if (terminatedCheckBox.isSelected()) {
                lineChart.setTitle("Terminated Filter Impedance");
            } else {
                lineChart.setTitle("Unterminated Filter Impedance");           	
            }
            series.setName("Ouput Impedance Plot");       	
        } else {
            yAxis.setLabel("Gain (dB)");
            lineChart.setTitle("Filter Gain");
            series.setName("Gain Plot");       	        	
            series2.setName("CurveFit Plot");       	        	
        }
                 
 		
		Integer freq = 0;
        double dbTotal = 0.0;
        double dbAverage = 0.0;
        
    	dbList = new ArrayList<Double>();
    	zinList = new ArrayList<Complex>();
    	zoutList = new ArrayList<Complex>();
    	freqList = new ArrayList<Integer>();
		
		for (freq=fStart; freq<fEnd; freq+=fInc) {
			calculateReactance (freq);
			
			Complex Zout = new Complex(0, 0);
			Complex Zin = new Complex(0, 0);
			Zin = calculateZin();
			Zout = calculateZout();

			
			CircuitParameters cp = new CircuitParameters();			
			cp = calculateCircuitParameters ();
			
			double db = 20.0*Math.log10(cp.getGain().abs());
			String dbs = String.format("%.3f", db );
			String zins = String.format("%.3f", Zin.abs() );
			String zouts = String.format("%.3f", Zout.abs() );
			if (printDataCheckBox.isSelected()) {
				textArea.appendText("Freq: " + freq + "\n");
				textArea.appendText("\tZin: " + zins + " Zout: " + zouts + "\n");
				textArea.appendText("\tdB: "  + cp.getGain().showValue() + " mag: " + dbs + "\n");
				textArea.appendText("\tVout: "  + cp.getVoltage("Vout").showValue() + " (" + cp.getVoltage("Vout").abs() + ")\n");
				textArea.appendText("\tComplex Zin: " +  Zin.showValue() + " Zout: " +  Zin.showValue() + "\n");
				
			}
	        if (plotZButton.isSelected()) {
	        	series.getData().add(new XYChart.Data(freq, Zout.abs()));
	        } else {
	        	series.getData().add(new XYChart.Data(freq, db));	        	
	        }	
	        
			dbList.add(db);
			zinList.add(Zin);
			zoutList.add(Zout);
			freqList.add(freq);
			dbTotal += db;
		
		}
		
		dbAverage = dbTotal / ((fEnd-fStart)/fInc);
		
		// Get centre frequency
		Integer lowFreq = 0;
		Integer highFreq = 0;
		boolean rising = true;
		boolean done = false;
		double minDB = dbList.get( (int) Math.round( ((fEnd-fStart)/fInc/2) ) );
		double minZ = zoutList.get( (int) Math.round( ((fEnd-fStart)/fInc/2) ) ).abs();
		for (Integer i=0; i<dbList.size()-2; i++) {
			
			if (!done && rising && dbList.get(i) <= dbAverage && dbList.get(i+1) > dbAverage && dbList.get(i+2) > dbAverage) {
				rising = false;
				lowFreq = freqList.get(i);
			}
			
			if (!done && !rising && dbList.get(i) >= dbAverage && dbList.get(i+2) < dbAverage && dbList.get(i+2) < dbAverage) {
				highFreq = freqList.get(i);
				done = true;
			}
			
			if (dbList.get(i) < minDB) minDB = dbList.get(i);
			if (zoutList.get(i).abs() < minZ) minZ = zoutList.get(i).abs();
		}
		fCentre = lowFreq + (highFreq-lowFreq)/2;

		done = false;
		Integer el = 0;
		// Get Zin/Zout and db at centre frequency
		for (Integer i=0; i<freqList.size()-1; i++) {
			if (!done && fCentre >= freqList.get(i) && fCentre < freqList.get(i+1)) {
				done = true;
				zinCentre = zinList.get(i).abs();
				zoutCentre = zoutList.get(i).abs();
				dbCentre = dbList.get(i);
				el = i;
			}
		}
		String freqs = String.format("%d", fCentre );;
		String dbs = String.format("%.1f", dbCentre );
		String zins = String.format("%.1f", zinCentre );
		String zouts = String.format("%.1f", zoutCentre );
		textArea.appendText("Peak Freq: "  + freqs + " dB: " + dbs + " Zin: " + zins + " Zout: " + zouts + "\n");
		textArea.appendText("Complex Zin: " + zinList.get(el).showValue() + " Zout: " + zoutList.get(el).showValue() + "\n");

		
		WeightedObservedPoints obs = new WeightedObservedPoints();
		double minval, maxval;
		boolean isNeg, isZero;
		double ripple, rsquared, average, se_line, se_avg;
		
		ripple = 0;
		rsquared = 0;
		average = 0;
		se_line = 0;
		se_avg = 0;
		minval = 655535;
		maxval = -655535;
		isNeg = false;
		isZero = false;		
		
		lineChart.setCreateSymbols(false);
        Scene plotScene  = new Scene(lineChart,800,600);
        
		if (printDataCheckBox.isSelected()) {
			textArea.appendText("\rRaw Data Dump:\n");
		}
 
        if (plotDBButton.isSelected()) {
			double tempval, origval;
			double expon;
			
			tempval = 0;
			origval = 0;
			expon = 0;

	        if (plotDBButton.isSelected()) {
	        	series.getData().clear();	        	
	        }	

			for (Integer i=0; i<freqList.size(); i++) {				
				if (dbList.get(i) > maxval) maxval = dbList.get(i);
				if (dbList.get(i) < minval) minval = dbList.get(i);
				if (dbList.get(i) < 0) isNeg = true;
				if (dbList.get(i) == 0) isZero = true;
				
			}

			for (Integer i=0; i<freqList.size(); i++) {		
				if (isNeg) tempval = dbList.get(i) +  Math.abs(minval) + 1;
				else if (isZero)  tempval = dbList.get(i) + 1;
				else tempval = dbList.get(i);
				average +=  tempval;
				if (printDataCheckBox.isSelected()) {
					textArea.appendText(freqList.get(i) + "," + dbList.get(i) + "," + tempval + "\n");	
				}
		        obs.add(freqList.get(i),  tempval);
		        series.getData().add(new XYChart.Data(freqList.get(i), dbList.get(i)));	        	
			}
			average /= freqList.size();

	        
			// Instantiate a third-degree polynomial fitter.
//			final PolynomialCurveFitter fitter = PolynomialCurveFitter.create(3);
			// Retrieve fitted parameters (coefficients of the polynomial function).
//			final double[] coeff = fitter.fit(obs.toList());	

			final GaussianCurveFitter fitter = GaussianCurveFitter.create().withMaxIterations(2000);
			// Retrieve fitted parameters (coefficients of the polynomial function).
			double[] parameters = GaussianCurveFitter.create().fit(obs.toList());
			
			
			for (Integer i=0; i<freqList.size(); i++) {	
				if (isNeg) origval = dbList.get(i) +  Math.abs(minval) + 1;
				else if (isZero)  origval = dbList.get(i) + 1;
				else origval = dbList.get(i);
	
				expon = Math.pow((freqList.get(i)-parameters[1]),2) / 2 / Math.pow(parameters[2],2);
				tempval = parameters[0] * Math.exp(-expon);
				
				if (tempval >= 0 && origval >= 0) {
					ripple += Math.abs(origval-tempval) / Math.sqrt(tempval*origval);					
				}
				se_line += Math.pow(Math.abs(origval-tempval),2);
				se_avg += Math.pow(Math.abs(origval-average),2);
				
				if (isNeg) tempval -= (Math.abs(minval) + 1);
		        series2.getData().add(new XYChart.Data(freqList.get(i), tempval));	        	
			}
		    lineChart.getData().addAll(series, series2); 
		    
		    rsquared = 1-se_line/se_avg;
			if (printDataCheckBox.isSelected()) {
				textArea.appendText("Gaussian Fit Parameters, Len: " + parameters.length + " [0]: " +  parameters[0] + 
						" [1]: " +  parameters[1] + " [2]: " +  parameters[2] + "\n");
			    textArea.appendText("Overall Fit. RSq: " + rsquared + " Deviation: " + ripple + "\n");				
			}

			GenerateFitData (parameters[0], parameters[1], parameters[2]);
			bwd = new BandwidthData (0, 0, 0);
			bwd = GetBandwidthData();	
			String fcs = String.format("%.0f", bwd.getFc() );
			String bwds = String.format("%.0f", bwd.getBw() );
			String qs = String.format("%.0f", bwd.getQ() );
			String ils = String.format("%.2f", bwd.getiLoss() );
			textArea.appendText("Gaussian Fit.  Fc: " + fcs + " Bwd: " + bwds + " Q: " + qs + " iLoss: " + ils + "\n");		
		    
        } else {
            lineChart.getData().add(series); 
        }
        
        stage.setScene(plotScene);
        stage.show();	
        
        return;
        
	}
	
	@FXML 
	public void Design (ActionEvent event) {
    	double C1, C2, C3, C4, C5;
    	double k12, k23, k34, q, rend;
    	double cmavg, lmavg, rmavg, cpavg;
    	int order;
    	
		if (!loadCrystals()) {
			note.alert ("Inproper Values", "One or more of the crystal data values are incorrect");
			return;
		}
		if (!loadCapacitors()) {
			note.alert ("Inproper Data Values", "One or more of the capacitor data values are incorrect");
			return;
		}

    	double f1, f2, f3, f4;
    	double favg;
    	
    	f1 = 1 / (2 * Math.PI * Math.sqrt(y1.getCm() * y1.getLm()));
    	f2 = 1 / (2 * Math.PI * Math.sqrt(y2.getCm() * y2.getLm()));
    	f3 = 1 / (2 * Math.PI * Math.sqrt(y3.getCm() * y3.getLm()));
    	f4 = 1 / (2 * Math.PI * Math.sqrt(y4.getCm() * y4.getLm()));
    	
    	favg = Math.pow((f1*f2*f3*f4),0.25);
		
		cmavg = Math.pow( (y1.getCm()*y2.getCm()*y3.getCm()*y4.getCm()), 0.25);
		lmavg = Math.pow( (y1.getLm()*y2.getLm()*y3.getLm()*y4.getLm()), 0.25);
		rmavg = Math.pow( (y1.getRm()*y2.getRm()*y3.getRm()*y4.getRm()), 0.25);
		cpavg = Math.pow( (y1.getCc()*y2.getCc()*y3.getCc()*y4.getCc()), 0.25);
		
	   	favg = 1 / (2 * Math.PI * Math.sqrt(cmavg * lmavg));
	   	
		String f1s = String.format("%.0f", f1 );
		String f2s = String.format("%.0f", f2 );
		String f3s = String.format("%.0f", f3 );
		String f4s = String.format("%.0f", f4 );
		String favgs = String.format("%.0f", favg );
		
		order = 4;
		if (chebyshevButton.isSelected()) {
			filterType = "Chebyshev0.1dB";
			
		} else if (butterworthButton.isSelected()) {
			filterType = "Butterworth";
			
		}
		
		if (bandwidth <= 300 || bandwidth > 3000) {
			textArea.appendText("Value for bandwidth must be between 300 to 3000 Hz\n");
			return;
		} 
		
		order = 4;
		
		if (filterType.contains("Chebyshev0.1dB") ) {		
			// TBD
			textArea.appendText("\n\n******** Design 4th Order Chebyshev BPF with 0.1 dB Ripple ********\n");		
			return;
			
		} else if (filterType.contains("Butterworth") ) {	
			// TBD
			textArea.appendText("\n\n******** Design  4th Order Butterworth BPF ********\n");
			return;
			
		} else if (filterType.contains("Cohn") ) {
			textArea.appendText("\n\n******** Design 4th Order Cohn BPF ********\n");
			textArea.appendText("Resonant Frequencies,  Y1: " + f1s + " Y2: " + f2s + " Y3: " + f3s 
					+ " Y: " + f4s + "\n");
			textArea.appendText("Designing for centre frequency: " + favgs + "\n");

			k12 = k23 = k34 = Math.exp(Math.log(2)/(double)order)/2;
			q = 1/k12;
			C1 = C2 = C3 = C4 = cmavg*favg / (k12 * bandwidth);
			rend = bandwidth * lmavg * 2 * Math.PI / q - rmavg;
			
			
			C1 /= pico;
			DecimalFormat decimalFormat = new DecimalFormat("#");
			c1Text.setText(decimalFormat.format(C1));
			c2Text.setText(decimalFormat.format(C1));
			c3Text.setText(decimalFormat.format(C1));
			c4Text.setText(decimalFormat.format(C1));
			c5Text.setText(decimalFormat.format(C1));
			
			ZOUT.setImaginary(0);
			ZIN.setImaginary(0);
			ZOUT.setReal(Math.ceil(rend));
			ZIN.setReal(Math.ceil(rend));
			zinRealText.setText(Double.toString(Math.ceil(rend)));
	   		zinImagText.setText(Double.toString(0));
	   		zoutRealText.setText(Double.toString(Math.ceil(rend)));
	   		zoutImagText.setText(Double.toString(0));

			textArea.appendText("\nCalculating Loop Frequencies with New Capacitor Values\n");
			GetResonantFrequencies();
		}		
		
	}
	

	@FXML 
	public void MeshTune (ActionEvent event) {
		  	
	    //populating the series with data. This also checks the data
		if (!loadCrystals()) {
			note.alert ("Inproper Values", "One or more of the crystal data values are incorrect");
			return;
		}
		if (!loadCapacitors()) {
			note.alert ("Inproper Data Values", "One or more of the capacitor data values are incorrect");
			return;
		}
		if (!loadFrequencies()) {
			note.alert ("Inproper Data Values", "One or more of the frequency data values are incorrect");
			return;
		}
				
		textArea.appendText("\n\n******** Loop Resonant Frequency Tuning ********\n");		

    	double c34, c45, f34, f45, c13, f13, c52, f52;
    	double favg, d1, d2, d3, d4;
    	
		c13 = 1/ (1/ c1.getC() + 1/c3.getC() + 1/y1.getCm());
    	f13 = 1 / (2 * Math.PI * Math.sqrt(c13 * y1.getLm()));

    	c34 = 1/ (1/ c3.getC() + 1/c4.getC() + 1/y2.getCm());
    	f34 = 1 / (2 * Math.PI * Math.sqrt(c34 * y2.getLm()));

    	c45 = 1/ (1/ c4.getC() + 1/c5.getC() + 1/y3.getCm());
    	f45 = 1 / (2 * Math.PI * Math.sqrt(c45 * y3.getLm()));

    	c52 = 1/ (1/c5.getC() + 1/c2.getC() + 1/y4.getCm());
    	f52 = 1 / (2 * Math.PI * Math.sqrt(c52 * y4.getLm()));

    	
		String f13s = String.format("%.0f", f13 );
		String f34s = String.format("%.0f", f34 );
		String f45s = String.format("%.0f", f45 );
		String f52s = String.format("%.0f", f52 );
   	
		textArea.appendText("Resonant Frequencies, Loop 1: " + f13s + " Loop 2: " + f34s + " Loop 3: " + f45s 
				+ " Loop 4: " + f52s + "\n");
    	
    	favg = Math.pow((f13*f34*f45*f52),0.25);
    	d1 = (favg-f13);
    	d2 = (favg-f34);
    	d3 = (favg-f45);
    	d4 = (favg-f52);

		String favgs = String.format("%.0f", favg );
		String d1s = String.format("%.0f", d1 );
		String d2s = String.format("%.0f", d2 );
		String d3s = String.format("%.0f", d3 );
		String d4s = String.format("%.0f", d4 );
   	
		textArea.appendText("Geometric Freq Average (GFA): " + favgs + " Delta 1: " + d1s + " Delta 2: " + d2s 
    				+ " Delta 3: " + d3s + " Delta 4: " + d4s + "\n");
		
		textArea.appendText("\nTry Matching Loops with GFA...\n");		
		double cn1, cn2, cn3, cn4, cn5;
		double ctemp, cfixed;
		String cc, cn, cd, cn1s, cn2s, cn3s, cn4s, cn5s;
		
		cfixed = 1 / Math.pow ((2 * Math.PI * favg),2);
		
		ctemp = cfixed / y1.getLm();
		cc = String.format("%.3f", c13/femto);
		cn = String.format("%.3f", ctemp/femto);
		cn1 = 1 / (1/ctemp - 1/y1.getCm());
		cn1s = String.format("%.1f pF", cn1/pico);
		if (cn1 > 0) {
			textArea.appendText("Current: "  + cc + " should be: " + cn + " Need C1 + C3 =  " + cn1s + "\n");
			if (cn1 < c1.getC()) {
				cn3 = 1 / (1/cn1 - 1/c1.getC());
				cn3s = String.format("%.1f pF", cn3/pico);
				textArea.appendText("Try C3 = " + cn3s + "\n");    	
			} else if (cn1 < c3.getC()){
				cn3 = 1 / (1/cn1 - 1/c3.getC());
				cn3s = String.format("%.1f pF", cn3/pico);
				textArea.appendText("Try C1 = " + cn3s + "\n");    	
			}
		
		} else {
			textArea.appendText("Current: "  + cc + " should be: " + cn + " Cannot adjust C1 & C3 to match" + "\n");			
		}
					    	
		ctemp = cfixed / y2.getLm();
		cc = String.format("%.3f", c34/femto);
		cn = String.format("%.3f", ctemp/femto);
		cn1 = 1 / (1/ctemp - 1/y2.getCm());
		cn1s = String.format("%.1f pF", cn1/pico);
		if (cn1 > 0) {
			textArea.appendText("Current: "  + cc + " should be: " + cn + " Need C3 + C4 =  " + cn1s + "\n");
			if (cn1 < c4.getC()) {
				cn3 = 1 / (1/cn1 - 1/c4.getC());
				cn3s = String.format("%.1f pF", cn3/pico);
				textArea.appendText("Try C3 = " + cn3s + "\n");    	
			} else if (cn1 < c3.getC()){
				cn3 = 1 / (1/cn1 - 1/c3.getC());
				cn3s = String.format("%.1f pF", cn3/pico);
				textArea.appendText("Try C4 = " + cn3s + "\n");    	
			}
		} else {
			textArea.appendText("Current: "  + cc + " should be: " + cn + " Cannot adjust C3 & C4 to match" + "\n");			
		}
					    	

		ctemp = cfixed / y3.getLm();
		cc = String.format("%.3f", c45/femto);
		cn = String.format("%.3f", ctemp/femto);
		cn1 = 1 / (1/ctemp - 1/y3.getCm());
		cn1s = String.format("%.1f pF", cn1/pico);
		if (cn1 > 0) {
			textArea.appendText("Current: "  + cc + " should be: " + cn + " Need C4 + C5 =  " + cn1s + "\n");
			if (cn1 < c4.getC()) {
				cn3 = 1 / (1/cn1 - 1/c4.getC());
				cn3s = String.format("%.1f pF", cn3/pico);
				textArea.appendText("Try C5 = " + cn3s + "\n");    	
			} else if (cn1 < c5.getC()){
				cn3 = 1 / (1/cn1 - 1/c5.getC());
				cn3s = String.format("%.1f pF", cn3/pico);
				textArea.appendText("Try C4 = " + cn3s + "\n");    	
			}
		} else {
			textArea.appendText("Current: "  + cc + " should be: " + cn + " Cannot adjust C4 & C5 to match" + "\n");			
		}
					    	
		
		ctemp = cfixed / y4.getLm();
		cc = String.format("%.3f", c52/femto);
		cn = String.format("%.3f", ctemp/femto);
		cn1 = 1 / (1/ctemp - 1/y4.getCm());
		cn1s = String.format("%.1f pF", cn1/pico);
		if (cn1 > 0) {
			textArea.appendText("Current: "  + cc + " should be: " + cn + " Need C5 + C2 =  " + cn1s + "\n");
			if (cn1 < c5.getC()) {
				cn3 = 1 / (1/cn1 - 1/c5.getC());
				cn3s = String.format("%.1f pF", cn3/pico);
				textArea.appendText("Try C2 = " + cn3s + "\n");    	
			} else if (cn1 < c2.getC()){
				cn3 = 1 / (1/cn1 - 1/c2.getC());
				cn3s = String.format("%.1f pF", cn3/pico);
				textArea.appendText("Try C5 = " + cn3s + "\n");    	
			}
		} else {
			textArea.appendText("Current: "  + cc + " should be: " + cn + " Cannot adjust C5 & C2 to match" + "\n");			
		}
					    	
		
		textArea.appendText("\nMatching Loops with Minimum Freq Delta\n");		
	
		double mindelta = favg*2;
		double minc1, minc2, minc3, minc4, minc5;
		double minf34, minf45, minf13, minf52;
		minc1 = minc2 = minc3 = minc4 = minc5 = 0;
		minf34 = minf45 = minf13 = minf52 = 0;

		textArea.appendText("Try Tuning Loops 2 and 3...\n");		
		for (cn4=c4.getC()*.60; cn4<c4.getC()*1.40; cn4+=5*pico) {
	    	c34 = 1/ (1/c3.getC() + 1/cn4 + 1/y2.getCm());
	    	f34 = 1 / (2 * Math.PI * Math.sqrt(c34 * y2.getLm()));

	    	c45 = 1/ (1/cn4 + 1/c5.getC() + 1/y3.getCm());
	    	f45 = 1 / (2 * Math.PI * Math.sqrt(c45 * y3.getLm()));
	    	
	    	d3 = Math.abs(f45-f34);
	    	if (d3 < mindelta) {
	    		minc4 = cn4;
	    		mindelta = d3;
	    		minf34 = f34;
	    		minf45 = f45;
	    	}
		}
		f34s = String.format("%.0f", minf34 );
		f45s = String.format("%.0f", minf45 );
		d3s = String.format("%.0f", mindelta );
		cn4s = String.format("%.0f pF", minc4/pico );
		textArea.appendText("Loop 2/3 Tuned F34: " + f34s + " F45: " + f45s + " Delta: " + d3s + " for C4: " + cn4s +"\n");

		textArea.appendText("Try Tuning Loops 3 and 4...\n");	
		mindelta = favg*2;
		for (cn5=c5.getC()*.60; cn5<c5.getC()*1.40; cn5+=5*pico) {
	    	c45 = 1/ (1/minc4 + 1/cn5 + 1/y3.getCm());
	    	f45 = 1 / (2 * Math.PI * Math.sqrt(c45 * y3.getLm()));
	    	
	    	c52 = 1/ (1/cn5 + 1/c2.getC() + 1/y4.getCm());
	    	f52 = 1 / (2 * Math.PI * Math.sqrt(c52 * y4.getLm()));
	    	
	    	d4 = Math.abs(f45-f52);
	    	if (d3 < mindelta) {
	    		minc5 = cn5;
	    		mindelta = d4;
	    		minf34 = f45;
	    		minf52 = f52;
	    	}
		}
		f45s = String.format("%.0f", minf45 );
		f52s = String.format("%.0f", minf52 );
		d4s = String.format("%.0f", mindelta );
		cn5s = String.format("%.0f pF", minc5/pico );
		textArea.appendText("Loop 3/4 Tuned F45: " + f45s + " F52: " + f52s + " Delta: " + d4s + " for C5: " + cn5s +"\n");

		textArea.appendText("Try Tuning Loops 1 and 2...\n");	
		mindelta = favg*2;
		for (cn3=c3.getC()*.60; cn3<c3.getC()*1.40; cn3+=5*pico) {
			c13 = 1/ (1/c1.getC() + 1/cn3 + 1/y1.getCm());
	    	f13 = 1 / (2 * Math.PI * Math.sqrt(c13 * y1.getLm()));
	    	
	    	c34 = 1/ (1/cn3 + 1/minc4 + 1/y2.getCm());
	    	f34 = 1 / (2 * Math.PI * Math.sqrt(c34 * y2.getLm()));
	    	
	    	d1 = Math.abs(f13-f34);
	    	if (d1 < mindelta) {
	    		minc3 = cn3;
	    		mindelta = d1;
	    		minf13 = f13;
	    		minf34 = f34;
	    	}
		}
		f34s = String.format("%.0f", minf34 );
		f13s = String.format("%.0f", minf13 );
		d1s = String.format("%.0f", mindelta );
		cn3s = String.format("%.0f pF", minc3/pico );
		textArea.appendText("Loop 3/4 Tuned F13: " + f13s + " F34: " + f34s + " Delta: " + d1s + " for C3: " + cn3s +"\n");
		
			
	}
	
	private void GetResonantFrequencies () {
		
    	
    	double c34, c45, f34, f45, c13, f13, c52, f52;
    	double favg, d1, d2, d3, d4;
    	
		if (!loadCrystals()) {
			note.alert ("Inproper Values", "One or more of the crystal data values are incorrect");
			return;
		}
		if (!loadCapacitors()) {
			note.alert ("Inproper Data Values", "One or more of the capacitor data values are incorrect");
			return;
		}

		c13 = 1/ (1/ c1.getC() + 1/c3.getC() + 1/y1.getCm());
    	f13 = 1 / (2 * Math.PI * Math.sqrt(c13 * y1.getLm()));
    	
    	c34 = 1/ (1/ c3.getC() + 1/c4.getC() + 1/y2.getCm());
    	f34 = 1 / (2 * Math.PI * Math.sqrt(c34 * y2.getLm()));
    	
    	c45 = 1/ (1/ c4.getC() + 1/c5.getC() + 1/y3.getCm());
    	f45 = 1 / (2 * Math.PI * Math.sqrt(c45 * y3.getLm()));
    	
    	c52 = 1/ (1/ c1.getC() + 1/c3.getC() + 1/y1.getCm());
    	f52 = 1 / (2 * Math.PI * Math.sqrt(c52 * y4.getLm()));
    	
    	
		String f13s = String.format("%.0f", f13 );
		String f34s = String.format("%.0f", f34 );
		String f45s = String.format("%.0f", f45 );
		String f52s = String.format("%.0f", f52 );
   	
		textArea.appendText("Resonant Frequencies, Loop 1: " + f13s + " Loop 2: " + f34s + " Loop 3: " + f45s 
				+ " Loop 4: " + f52s + "\n");
    	
    	favg = Math.pow((f13*f34*f45*f52),0.25);
//    	favg = (f13+f34+f45+f52)/4;
    	d1 = (favg-f13);
    	d2 = (favg-f34);
    	d3 = (favg-f45);
    	d4 = (favg-f52);

		String favgs = String.format("%.0f", favg );
		String d1s = String.format("%.0f", d1 );
		String d2s = String.format("%.0f", d2 );
		String d3s = String.format("%.0f", d3 );
		String d4s = String.format("%.0f", d4 );
   	
		textArea.appendText("Geometric Average: " + favgs + " Delta 1: " + d1s + " Delta 2: " + d2s 
    				+ " Delta 3: " + d3s + " Delta 4: " + d4s + "\n");

		
	}
	
	@FXML 
	public void Optimize (ActionEvent event) {

		FitData fitdata = new FitData (-1,-1);
		
    	ArrayList<Double> rsList ;
    	ArrayList<Double> ripList ;
    	ArrayList<Double> zList;
    	ArrayList<Double> ampList;
    	ArrayList<Double> sigmaList;
    	ArrayList<Double> muList;
    	ArrayList<Double> c3List;
    	ArrayList<Double> c4List;
		
    	
		if (!optimizeCButton.isSelected() && !optimizeZButton.isSelected()) {
		    textArea.appendText("You must select optimize C or Z to use this function\n");
		    return;
		}
		
		textArea.appendText("\n\n******** Optimize Parameters ********\n");		
		
		if (loopInfoButton.isSelected()) {
			GetResonantFrequencies();			
		}
		
		int iter;
		iter = 0;
		if (optimizeZButton.isSelected()) {
			double zinc, zmax;

			ZOUT.setImaginary(0);
			ZOUT.setReal(50);
			ZIN.setImaginary(0);
			ZIN.setReal(50);
			zmax = 1000;
			zinc = 20;
			
			boolean again;
			again = true;
			
	    	rsList = new ArrayList<Double>();
	    	ripList = new ArrayList<Double>();
	    	zList = new ArrayList<Double>();
	    	ampList = new ArrayList<Double>();
	    	sigmaList = new ArrayList<Double>();
	    	muList = new ArrayList<Double>();
			while (again) {
				fitdata = SingleOptimizeSweep();
				if (printDataCheckBox.isSelected()) {
					textArea.appendText("Iteration: " + iter + " Zin: " + ZIN.getReal() + " Zout: " + ZOUT.getReal() + " RSq: " + 
								fitdata.getRsquared() + " Ripple: " + fitdata.getRipple() + "\n");					
				}
				
				ripList.add(fitdata.getRipple());
				rsList.add(fitdata.getRsquared());
				ampList.add(fitdata.getAmp());
				muList.add(fitdata.getMu());
				sigmaList.add(fitdata.getSigma());
				zList.add(ZOUT.getReal());
				
				ZOUT.setReal(ZOUT.getReal()+zinc);
				ZIN.setReal(ZIN.getReal()+zinc);
				iter++;
				if (ZOUT.getReal() > zmax) {
					again = false;
				}
			}
			double rsmax = 0;
			int loc = 0;
			for (int i=0; i<rsList.size(); i++) {
				if (rsList.get(i) > rsmax) {
					rsmax = rsList.get(i);
					loc = i;
				}
			}
			if (printDataCheckBox.isSelected()) {
				textArea.appendText("Best Rsq Fit at: " + loc + " Z: " + zList.get(loc) + " RSq: " + rsList.get(loc) + " Deviation: " + ripList.get(loc) + "\n");
			} else {
				textArea.appendText("Best Rsq Fit at: " + loc + " Z: " + zList.get(loc) + "\n");
			}
			rsmax = 1000;
			loc = 0;
			for (int i=0; i<rsList.size(); i++) {
				if (ripList.get(i) < rsmax) {
					rsmax = ripList.get(i);
					loc = i;
				}
			}
			if (printDataCheckBox.isSelected()) {
				textArea.appendText("Best Dev Fit at: " + loc + " Z: " + zList.get(loc) + " RSq: " + rsList.get(loc) + " Deviation: " + ripList.get(loc) + "\n");
			} else {
				textArea.appendText("Best Dev Fit at: " + loc + " Z: " + zList.get(loc) + "\n");
			}

			GenerateFitData (ampList.get(loc), muList.get(loc), sigmaList.get(loc));
			
			BandwidthData bwd = new BandwidthData (0, 0, 0);
			bwd = GetBandwidthData();	
			String fcs = String.format("%.0f", bwd.getFc() );
			String bwds = String.format("%.0f", bwd.getBw() );
			String qs = String.format("%.0f", bwd.getQ() );
			String ils = String.format("%.2f", bwd.getiLoss() );
			textArea.appendText("Gaussian Fit.  Fc: " + fcs + " Bwd: " + bwds + " Q: " + qs + " iLoss: " + ils + "\n");		
			
			ZOUT.setImaginary(0);
			ZIN.setImaginary(0);
			ZOUT.setReal(zList.get(loc));
			ZIN.setReal(zList.get(loc));
			zinRealText.setText(Double.toString(zList.get(loc)));
	   		zinImagText.setText(Double.toString(0));
	   		zoutRealText.setText(Double.toString(zList.get(loc)));
	   		zoutImagText.setText(Double.toString(0));
			
		} else if (optimizeCButton.isSelected()) {
			double minC3, maxC3;
			double minC4, maxC4;
			double curc, cinc;
			
			if (!loadCapacitors()) {
				note.alert ("Inproper Data Values", "One or more of the capacitor data values are incorrect");
				return;
			}
			
			minC3 = c3.getC() * 0.80;
			maxC3 = c3.getC() * 1.20;
			minC4 = c4.getC() * 0.80;
			maxC4 = c4.getC() * 1.20;
			cinc = 5 * pico;
			
			textArea.appendText("Optimizing C3/C5\n");
			double tempc;
			
	    	rsList = new ArrayList<Double>();
	    	ripList = new ArrayList<Double>();
	    	zList = new ArrayList<Double>();
	    	ampList = new ArrayList<Double>();
	    	sigmaList = new ArrayList<Double>();
	    	muList = new ArrayList<Double>();
	    	c3List = new ArrayList<Double>();
	    	c4List = new ArrayList<Double>();
	    	
			for (curc=minC3; curc<maxC3; curc+=cinc ) {
				tempc = curc/pico;
				DecimalFormat decimalFormat = new DecimalFormat("#");
				c3Text.setText(decimalFormat.format(tempc));
				c5Text.setText(decimalFormat.format(tempc));
				
				fitdata = SingleOptimizeSweep();
				ripList.add(fitdata.getRipple());
				rsList.add(fitdata.getRsquared());
				ampList.add(fitdata.getAmp());
				muList.add(fitdata.getMu());
				sigmaList.add(fitdata.getSigma());
				c3List.add(c3.getC());
				
				if (printDataCheckBox.isSelected()) {
					textArea.appendText("Iteration: " + iter + " C3/C5: " + c3.getC()/pico + " RSq: " + 
								fitdata.getRsquared() + " Ripple: " + fitdata.getRipple() + "\n");					
				}
				
				
			}
			double rsmax = 0;
			int loc = 0;
			for (int i=0; i<rsList.size(); i++) {
				if (rsList.get(i) > rsmax) {
					rsmax = rsList.get(i);
					loc = i;
				}
			}
			if (printDataCheckBox.isSelected()) {
				textArea.appendText("Best Rsq Fit at: " + loc + " C3/C5: " + c3List.get(loc)/pico + " RSq: " + rsList.get(loc) + " Deviation: " + ripList.get(loc) + "\n");
			} else {
				textArea.appendText("Best Rsq Fit at: " + loc + " C3/C5: " + c3List.get(loc)/pico + "\n");
			}
			rsmax = 1000;
			loc = 0;
			for (int i=0; i<rsList.size(); i++) {
				if (ripList.get(i) < rsmax) {
					rsmax = ripList.get(i);
					loc = i;
				}
			}
			if (printDataCheckBox.isSelected()) {
				textArea.appendText("Best Dev Fit at: " + loc + " C3/C5: " + c3List.get(loc)/pico + " RSq: " + rsList.get(loc) + " Deviation: " + ripList.get(loc) + "\n");
			} else {
				textArea.appendText("Best Dev Fit at: " + loc + " C3/C5: " + c3List.get(loc)/pico + "\n");
			}

			GenerateFitData (ampList.get(loc), muList.get(loc), sigmaList.get(loc));
			
			BandwidthData bwd = new BandwidthData (0, 0, 0);
			bwd = GetBandwidthData();	
			
			String fcs = String.format("%.0f", bwd.getFc() );
			String bwds = String.format("%.0f", bwd.getBw() );
			String qs = String.format("%.0f", bwd.getQ() );
			String ils = String.format("%.2f", bwd.getiLoss() );
			textArea.appendText("Gaussian Fit.  Fc: " + fcs + " Bwd: " + bwds + " Q: " + qs + " iLoss: " + ils + "\n");		
			
			c3.setC(c3List.get(loc));
			c5.setC(c3List.get(loc));
			rsmax = c3List.get(loc)/pico;
			DecimalFormat decimalFormat = new DecimalFormat("#");
			c3Text.setText(decimalFormat.format(rsmax));
			c5Text.setText(decimalFormat.format(rsmax));

	    	rsList = new ArrayList<Double>();
	    	ripList = new ArrayList<Double>();
	    	zList = new ArrayList<Double>();
	    	ampList = new ArrayList<Double>();
	    	sigmaList = new ArrayList<Double>();
	    	muList = new ArrayList<Double>();
	    	c3List = new ArrayList<Double>();
	    	c4List = new ArrayList<Double>();

	    	textArea.appendText("Optimizing C4\n");
			for (curc=minC4; curc<maxC4; curc+=cinc ) {
				tempc = curc/pico;
				decimalFormat = new DecimalFormat("#");
				c4Text.setText(decimalFormat.format(tempc));
				
				fitdata = SingleOptimizeSweep();
				ripList.add(fitdata.getRipple());
				rsList.add(fitdata.getRsquared());
				ampList.add(fitdata.getAmp());
				muList.add(fitdata.getMu());
				sigmaList.add(fitdata.getSigma());
				c4List.add(c4.getC());
				
				if (printDataCheckBox.isSelected()) {
					textArea.appendText("Iteration: " + iter + " C3/C5: " + c4.getC()/pico + " RSq: " + 
								fitdata.getRsquared() + " Ripple: " + fitdata.getRipple() + "\n");					
				}
				
				
			}
			rsmax = 0;
			loc = 0;
			for (int i=0; i<rsList.size(); i++) {
				if (rsList.get(i) > rsmax) {
					rsmax = rsList.get(i);
					loc = i;
				}
			}
			if (printDataCheckBox.isSelected()) {
				textArea.appendText("Best Rsq Fit at: " + loc + " C3/C5: " + c4List.get(loc)/pico + " RSq: " + rsList.get(loc) + " Deviation: " + ripList.get(loc) + "\n");
			} else {
				textArea.appendText("Best Rsq Fit at: " + loc + " C3/C5: " + c4List.get(loc)/pico + "\n");
			}
			rsmax = 1000;
			loc = 0;
			for (int i=0; i<rsList.size(); i++) {
				if (ripList.get(i) < rsmax) {
					rsmax = ripList.get(i);
					loc = i;
				}
			}
			if (printDataCheckBox.isSelected()) {
				textArea.appendText("Best Dev Fit at: " + loc + " C3/C5: " + c4List.get(loc)/pico + " RSq: " + rsList.get(loc) + " Deviation: " + ripList.get(loc) + "\n");
			} else {
				textArea.appendText("Best Dev Fit at: " + loc + " C3/C5: " + c4List.get(loc)/pico + "\n");
			}

			GenerateFitData (ampList.get(loc), muList.get(loc), sigmaList.get(loc));
			
			bwd = new BandwidthData (0, 0, 0);
			bwd = GetBandwidthData();	
			
			fcs = String.format("%.0f", bwd.getFc() );
			bwds = String.format("%.0f", bwd.getBw() );
			qs = String.format("%.0f", bwd.getQ() );
			ils = String.format("%.2f", bwd.getiLoss() );
			textArea.appendText("Gaussian Fit.  Fc: " + fcs + " Bwd: " + bwds + " Q: " + qs + " iLoss: " + ils + "\n");		
						
			c4.setC(c4List.get(loc));
			rsmax = c4List.get(loc)/pico;
			decimalFormat = new DecimalFormat("#");
			c4Text.setText(decimalFormat.format(rsmax));			
		}
	}
	
	private FitData SingleOptimizeSweep () {

		FitData fitdata = new FitData (-1, -1, 0, 0, 0);
		
	    //populating the series with data. This also checks the data
		if (!loadCrystals()) {
			note.alert ("Inproper Values", "One or more of the crystal data values are incorrect");
			return fitdata;
		}
		if (!loadCapacitors()) {
			note.alert ("Inproper Data Values", "One or more of the capacitor data values are incorrect");
			return fitdata;
		}
		if (!loadFrequencies()) {
			note.alert ("Inproper Data Values", "One or more of the frequency data values are incorrect");
			return fitdata;
		}
		
		Integer freq = 0;
        
    	dbList = new ArrayList<Double>();
    	zinList = new ArrayList<Complex>();
    	zoutList = new ArrayList<Complex>();
    	freqList = new ArrayList<Integer>();
		
		for (freq=fStart; freq<fEnd; freq+=fInc) {
			calculateReactance (freq);
			
			Complex Zout = new Complex(0, 0);
			Complex Zin = new Complex(0, 0);
			Zin = calculateZin();
			Zout = calculateZout();
			
			CircuitParameters cp = new CircuitParameters();			
			cp = calculateCircuitParameters ();
			
			double db = 20.0*Math.log10(cp.getGain().abs());
	        
			dbList.add(db);
			zinList.add(Zin);
			zoutList.add(Zout);
			freqList.add(freq);
		
		}
			
		WeightedObservedPoints obs = new WeightedObservedPoints();
		double minval, maxval;
		boolean isNeg, isZero;
		double ripple, rsquared, average, se_line, se_avg;
		double tempval, origval;
		double expon;
		
		
		ripple = 0;
		rsquared = 0;
		average = 0;
		se_line = 0;
		se_avg = 0;
		minval = 655535;
		maxval = -655535;
		isNeg = false;
		isZero = false;
 
		tempval = 0;
		origval = 0;
		expon = 0;

		for (Integer i=0; i<freqList.size(); i++) {				
			if (dbList.get(i) > maxval) maxval = dbList.get(i);
			if (dbList.get(i) < minval) minval = dbList.get(i);
			if (dbList.get(i) < 0) isNeg = true;
			if (dbList.get(i) == 0) isZero = true;
			
		}

		for (Integer i=0; i<freqList.size(); i++) {		
			if (isNeg) tempval = dbList.get(i) +  Math.abs(minval) + 1;
			else if (isZero)  tempval = dbList.get(i) + 1;
			else tempval = dbList.get(i);
			average +=  tempval;
	        obs.add(freqList.get(i),  tempval);       	       	
		}
		average /= freqList.size();

        
        final GaussianCurveFitter fitter = GaussianCurveFitter.create().withMaxIterations(2000);
		// Retrieve fitted parameters (coefficients of the polynomial function).
		double[] parameters = GaussianCurveFitter.create().fit(obs.toList());
		
		
		for (Integer i=0; i<freqList.size(); i++) {	
			if (isNeg) origval = dbList.get(i) +  Math.abs(minval) + 1;
			else if (isZero)  origval = dbList.get(i) + 1;
			else origval = dbList.get(i);

			expon = Math.pow((freqList.get(i)-parameters[1]),2) / 2 / Math.pow(parameters[2],2);
			tempval = parameters[0] * Math.exp(-expon);
					
			if (tempval >= 0 && origval >= 0) {
				ripple += Math.abs(origval-tempval) / Math.sqrt(tempval*origval);					
			}
			se_line += Math.pow(Math.abs(origval-tempval),2);
			se_avg += Math.pow(Math.abs(origval-average),2);	        	
		}
	    
	    rsquared = 1-se_line/se_avg;
	        
		if (printDataCheckBox.isSelected()) {
			textArea.appendText("Gaussian Fit Parameters, Len: " + parameters.length + " [0]: " +  parameters[0] + 
					" [1]: " +  parameters[1] + " [2]: " +  parameters[2] + " Overall Fit.  Ripple: " + ripple + " RSq: " + rsquared + "\n");
		}
		
		fitdata = new FitData (rsquared, ripple, parameters[0], parameters[1], parameters[2]);
		
		return fitdata;
         
	}
	
	private void GenerateFitData (double amp, double mu, double sigma) {

    	dbFitList = new ArrayList<Double>();
		
		double expon = 0;
		double tempval = 0;
		
		for (Integer i=0; i<freqList.size(); i++) {	
			expon = Math.pow((freqList.get(i)-mu),2) / 2 / Math.pow(sigma,2);
			tempval = amp * Math.exp(-expon);
			dbFitList.add(tempval);		
		}
		
	}
	
	private BandwidthData GetBandwidthData () {
		BandwidthData bwd = new BandwidthData (0, 0, 0);

		Integer i = 0;
		Integer lowFreq = 0;
		Integer highFreq = 0;
		Integer lowLoc = 0;
		Integer highLoc = 0;
		Integer freqMax = 0;
		double dbMax = 0;
		
		for (i=0; i<dbFitList.size(); i++) {
	        if (dbFitList.get(i) > dbMax) {
	        	dbMax = dbFitList.get(i);
	        	freqMax = freqList.get(i);	
	        	lowLoc = i;
	        }		
		}
		
		bwd.setiLoss(dbList.get(lowLoc));
		bwd.setFc(freqMax);
		
		if (printDataCheckBox.isSelected()) {
			textArea.appendText("Guassian Peak Freq: " + bwd.getFc() + " Ins Loss: " +  bwd.getiLoss() + "\n");
		}
		
		
		// Get centre frequency
		boolean rising = true;
		boolean done = false;
		
		// -3db value
		double dbThresh = dbMax - 3;
		lowFreq = 0;
		highFreq = 0;
		lowLoc = 0;
		highLoc = 0;
		
		for (i=0; i<dbFitList.size()-2; i++) {
			
			if (!done && rising && dbFitList.get(i) <= dbThresh && dbFitList.get(i+1) > dbThresh && dbFitList.get(i+2) > dbThresh) {
				rising = false;
				lowFreq = freqList.get(i);
				lowLoc = i;
			}
			
			if (!done && !rising && dbFitList.get(i) >= dbThresh && dbFitList.get(i+2) < dbThresh && dbFitList.get(i+2) < dbThresh) {
				highFreq = freqList.get(i);
				highLoc = i;
				done = true;
			}
			
		}
		
		
		if (highFreq > lowFreq) {
			bwd.setBw( (highFreq-lowFreq) );
			bwd.setQ(bwd.getFc() / bwd.getBw());
		} else {
			bwd.setBw( 0 );			
		}
		
		if (printDataCheckBox.isSelected()) {
			textArea.appendText("Guassian Bwd: " + bwd.getBw() + " Q: " + bwd.getQ() + "\n");
		}
	
		return bwd;
		
	}
	
	@FXML 
	public void SingleShot (ActionEvent event) {
		proceed = true;
		
		if (!loadCrystals()) {
			note.alert ("Inproper Values", "One or more of the crystal data values are incorrect");
			return;
		}
		if (!loadCapacitors()) {
			note.alert ("Inproper Data Values", "One or more of the capacitor data values are incorrect");
			return;
		}
		
		if (loopInfoButton.isSelected()) {
			GetResonantFrequencies();			
		}

		textArea.appendText("\n\n******** Single Frequency Analysis ********\n");	
		
		try {
			if (!startFreqText.getText().isEmpty() && startFreqText.getText().length() > 0) {
				fStart = Integer.parseInt(startFreqText.getText().trim());
			} else {
				textArea.appendText("Value of start frequency is incorrect. Value must be in less than end frequency and in Hz\n");
				note.alert ("Inproper Data Values", "One or more of the frequency data values are incorrect");
				return;
			} 
		} catch (Exception e) {
			textArea.appendText("Improper frequency data entered: " + e.getMessage() + "\n");
			return;			
		}
		
		double freq = fStart;

		textArea.appendText("Freq: " + freq + "\n");	

		calculateReactance (freq);
		
		Complex Zout = new Complex(0, 0);
		Complex Zin = new Complex(0, 0);
		
		Zin = calculateZin();
		Zout = calculateZout();
		
		CircuitParameters cp = new CircuitParameters();			
		cp = calculateCircuitParameters ();
		
		double db = 20.0*Math.log10(cp.getGain().abs());
		String dbs = String.format("%.3f", db );
		String zins = String.format("%.3f", Zin.abs() );
		String zouts = String.format("%.3f", Zout.abs() );

		textArea.appendText("\tVj1: " + cp.getJunctionVoltages("Vj1").showValue() + "  Vj2: " + cp.getJunctionVoltages("Vj2").showValue() + "  Vj3: " + 
								cp.getJunctionVoltages("Vj3").showValue()+ "\n");
		textArea.appendText("\tVout: "  + cp.getVoltage("Vout").showValue() + "\n");
		textArea.appendText("\tZin: " +  Zin.showValue() + "  (" + zins + ")\n");
		textArea.appendText("\tZout: " +  Zout.showValue() + "  (" + zouts + ")\n");
		textArea.appendText("\tdB: "  + cp.getGain().showValue() + "  (" + dbs + ")\n");

		if (printDataCheckBox.isSelected()) {
			textArea.appendText("\n\nImpedances:\n");
			textArea.appendText("\tC1z: " + C1.showValueLong() + "\n");
			textArea.appendText("\tC2z: " + C2.showValueLong() + "\n");
			textArea.appendText("\tC3z: " + C3.showValueLong() + "\n");
			textArea.appendText("\tC4z: " + C4.showValueLong() + "\n");
			textArea.appendText("\tC5z: " + C5.showValueLong() + "\n");
			textArea.appendText("\tY1z: " + Y1.showValueLong() + "\n");
			textArea.appendText("\tY2z: " + Y2.showValueLong() + "\n");
			textArea.appendText("\tY3z: " + Y3.showValueLong() + "\n");
			textArea.appendText("\tY4z: " + Y4.showValueLong() + "\n");
		}
		
	}	
	
	
	private CircuitParameters calculateCircuitParameters () {
		CircuitParameters cp = new CircuitParameters();

		Complex z1 = new Complex(0, 0);
		Complex z2 = new Complex(0, 0);
		Complex z3 = new Complex(0, 0);
		Complex z4 = new Complex(0, 0);
		Complex z5 = new Complex(0, 0);
		Complex total = new Complex(0, 0);
		
		Complex Vj1 = new Complex(0, 0);
		Complex Vj2 = new Complex(0, 0);
		Complex Vj3 = new Complex(0, 0);
		
		Complex Vin = new Complex(1, 0);
		Complex Vout = new Complex(0, 0);	
		Complex gain = new Complex(0, 0);
		Complex i1 = new Complex(0, 0);
		Complex i2 = new Complex(0, 0);
		Complex i3 = new Complex(0, 0);
		Complex i4 = new Complex(0, 0);
		Complex i5 = new Complex(0, 0);
		Complex i6 = new Complex(0, 0);
		Complex i7 = new Complex(0, 0);
		
		if (!terminated) {
			z1 = Complex.addComplex(C1, Y1);  
			z2 = Complex.addComplex(Y3, C5); 	// Y3, C5
			z3 = Complex.parallel(C4, z2);   	// C4, Y3, C5
			z3.add(Y2);		
			
			z4 = Complex.parallel(C3, z3);
			total = Complex.addComplex(z1, z4);
			i1 = Complex.divComplex( Vin, total);
			Vj1 = Complex.subComplex( Vin, Complex.multComplex(i1, z1) );
			i2 = Complex.divComplex(Vj1, C3);
			i3 = Complex.subComplex(i1, i2);	
			
			Vj2 = Complex.subComplex( Vj1, Complex.multComplex(i3, Y2) );
			i4 = Complex.divComplex(Vj2, C4);
			i5 = Complex.subComplex(i3, i4);
			Vj3 = Complex.multComplex(i5, C5);
			Vout = Vj3.get();
			
		} else {
			z1 = Complex.addComplex(C2, Y4);  
			z1.add(ZOUT);  
			
			z2 = Complex.parallel(z1, C5); 		// ZOUT, C2, Y4, C5
			z2.add(Y3);
			
			z3 = Complex.parallel(C4, z2);   	// C4, Y3 
			z3.add(Y2);		
			
			z4 = Complex.parallel(C3, z3);
			z4.add(Y1);
			z4.add(C1);
			z4.add(ZIN);
			
			z5 = Complex.addComplex(ZIN, C1);
			z5.add(Y1);
			
			i1 = Complex.divComplex( Vin, z4);
			Vj1 = Complex.subComplex( Vin, Complex.multComplex(i1, z5) );
			
			i2 = Complex.divComplex(Vj1, C3);		// Current C3
			i3 = Complex.subComplex(i1, i2);		// Current Y2
			
			Vj2 = Complex.subComplex( Vj1, Complex.multComplex(i3, Y2) );
			
			i4 = Complex.divComplex(Vj2, C4);  		// Current C4
			i5 = Complex.subComplex(i3, i4);		// Current Y3
			
			Vj3 = Complex.subComplex( Vj2, Complex.multComplex(i5, Y3) );
			
			i6 = Complex.divComplex(Vj3, C5);
			i7 = Complex.subComplex(i5, i6);
		
			z1 = Complex.addComplex(C2, Y4);  
			Vout = Complex.subComplex( Vj3, Complex.multComplex(i7, z1) );
			
		}

		gain = Complex.divComplex(Vout, Vin);		

		cp.setGain(gain);
		cp.setCurrent("i1", i1);
		cp.setCurrent("i2", i2);
		cp.setCurrent("i3", i3);
		cp.setCurrent("i4", i4);
		cp.setCurrent("i5", i5);
		
		cp.setJunctionVoltages("Vj1", Vj1);
		cp.setJunctionVoltages("Vj2", Vj2);
		cp.setJunctionVoltages("Vj3", Vj3);
		
		cp.setVoltage("Vin", Vin);
		cp.setVoltage("Vout", Vout);	
				
		return cp;
	}
	
	
	
	
	private void calculateReactance (double freq) {
		
		C1 = new Complex(0, 0);
		C2 = new Complex(0, 0);
		C3 = new Complex(0, 0);
		C4 = new Complex(0, 0);
		C5 = new Complex(0, 0);
		Y1 = new Complex(0, 0);
		Y2 = new Complex(0, 0);
		Y3 = new Complex(0, 0);
		Y4 = new Complex(0, 0);
		
		C1 = c1.getImpedance(freq);
		C2 = c2.getImpedance(freq);
		C3 = c3.getImpedance(freq);
		C4 = c4.getImpedance(freq);
		C5 = c5.getImpedance(freq);
		
		Y1 = y1.getImpedance(freq);
		Y2 = y2.getImpedance(freq);
		Y3 = y3.getImpedance(freq);
		Y4 = y4.getImpedance(freq);			

	}
	
	private Complex calculateZin () {
		
		Complex Z1 = new Complex(0, 0);
		Complex Z2 = new Complex(0, 0);
		Complex Z3 = new Complex(0, 0);
		Complex Z4 = new Complex(0, 0);
		Complex Zin = new Complex(0, 0);

//Zin
		Z1 = C2.get();
		Z1.add(Y4);
		if (terminated) {
			Z1.add(ZOUT);
		}
		
		Z2 = Complex.parallel(Z1, C5);
		Z2.add(Y3);
		
		Z3 = Complex.parallel(Z2, C4);
		Z3.add(Y2);
		
		Z4 = Complex.parallel(Z3, C3);
		Z4.add(Y1);
		Z4.add(C1);
		
		Zin = Z4.get();

		return Zin;
		
	}

	
	private Complex calculateZout () {
		
		Complex Z1 = new Complex(0, 0);
		Complex Z2 = new Complex(0, 0);
		Complex Z3 = new Complex(0, 0);
		Complex Z4 = new Complex(0, 0);
		Complex Zout = new Complex(0, 0);
//Zout			
		Z1 = C1.get();
		Z1.add(Y1);
		if (terminated) {
			Z1.add(ZIN);
		}
		
		Z2 = Complex.parallel(Z1, C3);
		Z2.add(Y2);
		
		Z3 = Complex.parallel(Z2, C4);
		Z3.add(Y3);
		
		Z4 = Complex.parallel(Z3, C5);
		Z4.add(Y4);
		Z4.add(C2);
		
		Zout = Z4.get();

		return Zout;
	}
	

	
	private boolean loadFrequencies () {
		boolean status = true;
		
		fStart = 0;
		fEnd = 0;
		fInc = 0;

		try {
			if (!startFreqText.getText().isEmpty() && startFreqText.getText().length() > 0) {
				fStart = Integer.parseInt(startFreqText.getText().trim());
			} else {
				status = false;
				textArea.appendText("Value of start frequency is incorrect. Value must be in less than end frequency and in Hz\n");
			} 
			
			if (!endFreqText.getText().isEmpty() && endFreqText.getText().length() > 0) {
				fEnd = Integer.parseInt(endFreqText.getText().trim());
			} else {
				status = false;
				textArea.appendText("Value of end frequency is incorrect. Value must be in greater than start frequency and in Hz\n");
			} 
			
			if (!incFreqText.getText().isEmpty() && incFreqText.getText().length() > 0) {
				fInc = Integer.parseInt(incFreqText.getText().trim());
			} else {
				status = false;
				textArea.appendText("Value of frequency increment is incorrect. Value must be positive and less than start-end frequency and in Hz\n");
			} 
			
		} catch (Exception e) {
			textArea.appendText("Improper value entered for frequecy data: " + e.getMessage() + "\n");
			return false;
		}
		
		if (!status) return status;
		
		if (fInc <= 0) {
			status = false;
			textArea.appendText("Value of frequency increment is incorrect. Value must be positive and less than start-end frequency and in Hz\n");			
		}
		
		if (fEnd <= 0 || fEnd <= fStart) {
			status = false;
			textArea.appendText("Value of end frequency is incorrect. Value must be in greater than start frequency and in Hz\n");
		}
		
		if (fStart <= 0 || fStart >= fEnd) {
			status = false;
			textArea.appendText("Value of start frequency is incorrect. Value must be in less than end frequency and in Hz\n");
		}
				
		return status;
	}
	
	
	
	private boolean loadCrystals () {
		boolean status = true;

		y1 = new Crystal();
		y2 = new Crystal();
		y3 = new Crystal();
		y4 = new Crystal();
		
		try {
			if (!y1CText.getText().isEmpty() && y1CText.getText().length() > 0) {
				y1.setCm(Double.parseDouble(y1CText.getText().trim())*femto);
			} else {
				status = false;
				textArea.appendText("Value of crystal Y1 motional capacitor is incorrect. Value must be in femto Farads\n");
			} 
			
			if (!y2CText.getText().isEmpty() && y2CText.getText().length() > 0) {
				y2.setCm(Double.parseDouble(y2CText.getText().trim())*femto);
			} else {
				status = false;
				textArea.appendText("Value of crystal Y2 motional capacitor is incorrect. Value must be in femto Farads\n");
			} 

			if (!y3CText.getText().isEmpty() && y3CText.getText().length() > 0) {
				y3.setCm(Double.parseDouble(y3CText.getText().trim())*femto);
			} else {
				status = false;
				textArea.appendText("Value of crystal Y3 motional capacitor is incorrect. Value must be in femto Farads\n");
			} 

			if (!y4CText.getText().isEmpty() && y4CText.getText().length() > 0) {
				y4.setCm(Double.parseDouble(y4CText.getText().trim())*femto);
			} else {
				status = false;
				textArea.appendText("Value of crystal Y4 motional capacitor is incorrect. Value must be in femto Farads\n");
			} 

			if (!y1LText.getText().isEmpty() && y1LText.getText().length() > 0) {
				y1.setLm(Double.parseDouble(y1LText.getText().trim())*milla);
			} else {
				status = false;
				textArea.appendText("Value of crystal Y1 motional inductor is incorrect. Value must be in milla Henries\n");
			} 
			
			if (!y2LText.getText().isEmpty() && y2LText.getText().length() > 0) {
				y2.setLm(Double.parseDouble(y2LText.getText().trim())*milla);
			} else {
				status = false;
				textArea.appendText("Value of crystal Y2 motional inductor is incorrect. Value must be in milla Henries\n");
			} 

			if (!y3LText.getText().isEmpty() && y3LText.getText().length() > 0) {
				y3.setLm(Double.parseDouble(y3LText.getText().trim())*milla);
			} else {
				status = false;
				textArea.appendText("Value of crystal Y3 motional inductor is incorrect. Value must be in milla Henries\n");
			} 

			if (!y4LText.getText().isEmpty() && y4LText.getText().length() > 0) {
				y4.setLm(Double.parseDouble(y4LText.getText().trim())*milla);
			} else {
				status = false;
				textArea.appendText("Value of crystal Y4 motional inductor is incorrect. Value must be in milla Henries\n");
			} 
			
			if (!y1RText.getText().isEmpty() && y1RText.getText().length() > 0) {
				y1.setRm(Double.parseDouble(y1RText.getText().trim()));
			} else {
				status = false;
				textArea.appendText("Value of crystal Y1 motional resistor is incorrect. Value must be in ohms\n");
			} 
			
			if (!y2RText.getText().isEmpty() && y2RText.getText().length() > 0) {
				y2.setRm(Double.parseDouble(y2RText.getText().trim()));
			} else {
				status = false;
				textArea.appendText("Value of crystal Y2 motional resistor is incorrect. Value must be in ohms\n");
			} 
			
			if (!y3RText.getText().isEmpty() && y3RText.getText().length() > 0) {
				y3.setRm(Double.parseDouble(y3RText.getText().trim()));
			} else {
				status = false;
				textArea.appendText("Value of crystal Y3 motional resistor is incorrect. Value must be in ohms\n");
			} 
			
			if (!y4RText.getText().isEmpty() && y4RText.getText().length() > 0) {
				y4.setRm(Double.parseDouble(y4RText.getText().trim()));
			} else {
				status = false;
				textArea.appendText("Value of crystal Y4 motional resistor is incorrect. Value must be in ohms\n");
			} 
			
			if (!y1CSText.getText().isEmpty() && y1CSText.getText().length() > 0) {
				y1.setCc(Double.parseDouble(y1CSText.getText().trim())*pico);
			} else {
				y1.setCc(0);
				textArea.appendText("Value of crystal Y1 motional case capacitance is missing or invalid. Value must be in pico Farads.  Assuming its 0\n");
			} 
			
			if (!y2CSText.getText().isEmpty() && y2CSText.getText().length() > 0) {
				y2.setCc(Double.parseDouble(y2CSText.getText().trim())*pico);
			} else {
				y2.setCc(0);
				textArea.appendText("Value of crystal Y1 motional case capacitance is missing or invalid. Value must be in pico Farads.  Assuming its 0\n");
			} 
			
			if (!y3CSText.getText().isEmpty() && y3CSText.getText().length() > 0) {
				y3.setCc(Double.parseDouble(y3CSText.getText().trim())*pico);
			} else {
				y3.setCc(0);
				textArea.appendText("Value of crystal Y1 motional case capacitance is missing or invalid. Value must be in pico Farads.  Assuming its 0\n");
			} 
			
			if (!y4CSText.getText().isEmpty() && y4CSText.getText().length() > 0) {
				y4.setCc(Double.parseDouble(y4CSText.getText().trim())*pico);
			} else {
				y4.setCc(0);
				textArea.appendText("Value of crystal Y1 motional case capacitance is missing or invalid. Value must be in pico Farads.  Assuming its 0\n");
			} 
			
		} catch (Exception e) {
			textArea.appendText("Improper crystal data entered: " + e.getMessage() + "\n");
			return false;
		}
		
		
		return status;
			
	}	
	
	private boolean loadCapacitors () {
		// Numbers
		boolean status = true;
		c1 = new Capacitor();
		c2 = new Capacitor();
		c3 = new Capacitor();
		c4 = new Capacitor();
		c5 = new Capacitor();
		
		try {
			if (!c1Text.getText().isEmpty() && c1Text.getText().length() > 0) {
				c1.setC(Double.parseDouble(c1Text.getText().trim())*pico);
			} else {
				status = false;
				textArea.appendText("Value of capacitor C1 is incorrect. Value must be in pico Farads\n");
			} 

			if (!c2Text.getText().isEmpty() && c2Text.getText().length() > 0) {
				c2.setC(Double.parseDouble(c2Text.getText().trim())*pico);
			} else {
				status = false;
				textArea.appendText("Value of capacitor C2 is incorrect. Value must be in pico Farads\n");
			} 
			
			if (!c3Text.getText().isEmpty() && c3Text.getText().length() > 0) {
				c3.setC(Double.parseDouble(c3Text.getText().trim())*pico);
			} else {
				status = false;
				textArea.appendText("Value of capacitor C3 is incorrect. Value must be in pico Farads\n");
			} 
			
			if (!c4Text.getText().isEmpty() && c4Text.getText().length() > 0) {
				c4.setC(Double.parseDouble(c4Text.getText())*pico);
			} else {
				status = false;
				textArea.appendText("Value of capacitor C4 is incorrect. Value must be in pico Farads\n");
			} 
			
			if (!c5Text.getText().isEmpty() && c5Text.getText().length() > 0) {
				c5.setC(Double.parseDouble(c5Text.getText())*pico);
			} else {
				status = false;
				textArea.appendText("Value of capacitor C5 is incorrect. Value must be in pico Farads\n");
			} 
			
		} catch (Exception e) {
			textArea.appendText("Exception: " + e.getMessage() + "\n");
			return false;
		}
		
		
		return status;
			
	}
	
	private boolean isNumeric (String str) {
		return str.matches("^[0-9]+$");
	}
	
	@FXML 
	private void ExitProgram (ActionEvent event) {
		Stage stage = sceneController.getRootStage();
		stage.close();
		System.exit(0);
	}
	
    @FXML
    public void openFile() {	
		String fileName = "";
		Stage stage = sceneController.getRootStage();
	   	FileChooser fileChooser = new FileChooser();

		fileChooser.setTitle("Select file to save component values to");
		fileChooser.getExtensionFilters().addAll(
		         new ExtensionFilter("XML Files", "*.xml"));
		fileChooser.setInitialFileName("FA Parameters.xml");
		
		try {
			File f;
			f = new File(new File(".").getCanonicalPath());
			fileChooser.setInitialDirectory(f);
		} catch (IOException e) {
			textArea.appendText("Could not set filechooser default directory. Exception: " + e.getMessage() + "\n");
		}


		try {
			fileName = fileChooser.showOpenDialog(stage).getAbsolutePath();
		} catch (Exception e) {
			textArea.appendText("Could not open file to read configuration parameters from. Exception: " + e.getMessage() + "\n");
			return;
		}
    	
		ArrayList<SerializeDataSet> arraylist1;
    	try {
    		FileInputStream inputStream = new FileInputStream(fileName);
			XMLDecoder  decoder = new XMLDecoder (inputStream);
			arraylist1 = (ArrayList<SerializeDataSet>) decoder.readObject();
			decoder.close();
		} catch (Exception ex) {
			textArea.appendText("Exception: " + ex.getMessage() + "\n");
			return;
		} 
    	
    	filterType = "";
    	
    	for (SerializeDataSet sds :  arraylist1 ) {
    		switch (sds.getType()) {
			case "C1":
				c1Text.setText(sds.getValue());
				break;
			case "C2":
				c2Text.setText(sds.getValue());
				break;
			case "C3":
				c3Text.setText(sds.getValue());
				break;
			case "C4":
				c4Text.setText(sds.getValue());
				break;
			case "C5":
				c5Text.setText(sds.getValue());
				break;

			case "Y1Cm":
				y1CText.setText(sds.getValue());
				break;
			case "Y1Lm":
				y1LText.setText(sds.getValue());
				break;
			case "Y1Rm":
				y1RText.setText(sds.getValue());
				break;
			case "Y1Cc":
				y1CSText.setText(sds.getValue());
				break;
				
			case "Y2Cm":
				y2CText.setText(sds.getValue());
				break;
			case "Y2Lm":
				y2LText.setText(sds.getValue());
				break;
			case "Y2Rm":
				y2RText.setText(sds.getValue());
				break;
			case "Y2Cc":
				y2CSText.setText(sds.getValue());
				break;
		
			case "Y3Cm":
				y3CText.setText(sds.getValue());
				break;
			case "Y3Lm":
				y3LText.setText(sds.getValue());
				break;
			case "Y3Rm":
				y3RText.setText(sds.getValue());
				break;
			case "Y3Cc":
				y3CSText.setText(sds.getValue());
				break;
				
			case "Y4Cm":
				y4CText.setText(sds.getValue());
				break;
			case "Y4Lm":
				y4LText.setText(sds.getValue());
				break;
			case "Y4Rm":
				y4RText.setText(sds.getValue());
				break;
			case "Y4Cc":
				y4CSText.setText(sds.getValue());
				break;
				
			case "FStart":
				startFreqText.setText(sds.getValue());
				break;
			case "FEnd":
				endFreqText.setText(sds.getValue());
				break;
			case "Finc":
				incFreqText.setText(sds.getValue());
				break;  	
				
			case "Bandwidth":
				bandwidthText.setText(sds.getValue());
				break;  	
				
			case "FilterType":
				filterType = sds.getValue();
				if (filterType.contains("Chebyshev0.1dB")) {
					chebyshevButton.setSelected(true);
				} else if (filterType.contains("Butterworth")) {
					butterworthButton.setSelected(true);					
				} else if (filterType.contains("Cohn")) {
					cohnButton.setSelected(true);					
				}
				break;  			
				
			case "ZINREAL":
				zinRealText.setText(sds.getValue());
				break;
			case "ZINIMAG":
				zinImagText.setText(sds.getValue());
				break;
			case "ZOUTREAL":
				zoutRealText.setText(sds.getValue());
				break;
			case "ZOUTIMAG":
				zoutImagText.setText(sds.getValue());
				break;
    		
    		
    		}
    	}
    	
    	if (filterType.isEmpty()) {
			note.alert ("Missing Data", "No Filter Type Defined. Assuming Cohn");
			filterType = "Cohn";
			cohnButton.setSelected(true);					
    	}

    }

	
    @FXML
    public void saveFile() {	
    	
	    //populating the series with data. This also checks the data
		if (!loadCrystals()) {
			note.alert ("Inproper Values", "One or more of the crystal data values are incorrect");
			return;
		}
		if (!loadCapacitors()) {
			note.alert ("Inproper Data Values", "One or more of the capacitor data values are incorrect");
			return;
		}
		if (!loadFrequencies()) {
			note.alert ("Inproper Data Values", "One or more of the frequency data values are incorrect");
			return;
		}
    	
    	SerializeDataSet c1ds = new SerializeDataSet ("C1", c1Text.getText());
    	SerializeDataSet c2ds = new SerializeDataSet ("C2", c2Text.getText());
    	SerializeDataSet c3ds = new SerializeDataSet ("C3", c3Text.getText());
    	SerializeDataSet c4ds = new SerializeDataSet ("C4", c4Text.getText());
    	SerializeDataSet c5ds = new SerializeDataSet ("C5", c5Text.getText());
    	
    	SerializeDataSet y1cmds = new SerializeDataSet ("Y1Cm", y1CText.getText());
    	SerializeDataSet y1lmds = new SerializeDataSet ("Y1Lm", y1LText.getText());
    	SerializeDataSet y1rmds = new SerializeDataSet ("Y1Rm", y1RText.getText());
    	SerializeDataSet y1ccds = new SerializeDataSet ("Y1Cc", y1CSText.getText());

    	SerializeDataSet y2cmds = new SerializeDataSet ("Y2Cm", y2CText.getText());
    	SerializeDataSet y2lmds = new SerializeDataSet ("Y2Lm", y2LText.getText());
    	SerializeDataSet y2rmds = new SerializeDataSet ("Y2Rm", y2RText.getText());
    	SerializeDataSet y2ccds = new SerializeDataSet ("Y2Cc", y2CSText.getText());

    	SerializeDataSet y3cmds = new SerializeDataSet ("Y3Cm", y3CText.getText());
    	SerializeDataSet y3lmds = new SerializeDataSet ("Y3Lm", y3LText.getText());
    	SerializeDataSet y3rmds = new SerializeDataSet ("Y3Rm", y3RText.getText());
    	SerializeDataSet y3ccds = new SerializeDataSet ("Y3Cc", y3CSText.getText());

    	SerializeDataSet y4cmds = new SerializeDataSet ("Y4Cm", y4CText.getText());
    	SerializeDataSet y4lmds = new SerializeDataSet ("Y4Lm", y4LText.getText());
    	SerializeDataSet y4rmds = new SerializeDataSet ("Y4Rm", y4RText.getText());
    	SerializeDataSet y4ccds = new SerializeDataSet ("Y4Cc", y4CSText.getText());
    	
    	SerializeDataSet fsds = new SerializeDataSet ("FStart", startFreqText.getText());
    	SerializeDataSet feds = new SerializeDataSet ("FEnd", endFreqText.getText());
    	SerializeDataSet fids = new SerializeDataSet ("Finc", incFreqText.getText());  	
    	SerializeDataSet bw = new SerializeDataSet ("Bandwidth", bandwidthText.getText());  	
    	SerializeDataSet ftype = new SerializeDataSet ("FilterType", filterType);  	
    	
    	SerializeDataSet zinreds = new SerializeDataSet ("ZINREAL", zinRealText.getText());
    	SerializeDataSet zinimds = new SerializeDataSet ("ZINIMAG", zinImagText.getText());
    	SerializeDataSet zoutreds = new SerializeDataSet ("ZOUTREAL", zoutRealText.getText());
    	SerializeDataSet zoutimds = new SerializeDataSet ("ZOUTIMAG", zoutImagText.getText());        	
    	
	    ArrayList arrayList1 = new ArrayList();
	    arrayList1.add(c1ds);
	    arrayList1.add(c2ds);
	    arrayList1.add(c3ds);
	    arrayList1.add(c4ds);
	    arrayList1.add(c5ds);

	    arrayList1.add(y1cmds);
	    arrayList1.add(y1lmds);
	    arrayList1.add(y1rmds);
	    arrayList1.add(y1ccds);

	    arrayList1.add(y2cmds);
	    arrayList1.add(y2lmds);
	    arrayList1.add(y2rmds);
	    arrayList1.add(y2ccds);
	    
	    arrayList1.add(y3cmds);
	    arrayList1.add(y3lmds);
	    arrayList1.add(y3rmds);
	    arrayList1.add(y3ccds);
 
	    arrayList1.add(y4cmds);
	    arrayList1.add(y4lmds);
	    arrayList1.add(y4rmds);
	    arrayList1.add(y4ccds);

	    arrayList1.add(fsds);
	    arrayList1.add(feds);
	    arrayList1.add(fids);
	    arrayList1.add(bw);
	    arrayList1.add(ftype);
	    
	    arrayList1.add(zinreds);
	    arrayList1.add(zinimds);
	    arrayList1.add(zoutreds);
	    arrayList1.add(zoutimds);
    	
	    
		String fileName = "";
		Stage stage = sceneController.getRootStage();
	   	FileChooser fileChooser = new FileChooser();

		fileChooser.setTitle("Select file to save component values to");
		fileChooser.getExtensionFilters().addAll(
		         new ExtensionFilter("XML Files", "*.xml"));
		fileChooser.setInitialFileName("FA Parameters.xml");
		
		try {
			File f;
			f = new File(new File(".").getCanonicalPath());
			fileChooser.setInitialDirectory(f);
		} catch (IOException e) {
			textArea.appendText("Could not set filechooser default directory. Exception: " + e.getMessage() + "\n");
		}
		
		try {
			fileName = fileChooser.showSaveDialog(stage).getAbsolutePath();
		} catch (Exception e) {
			textArea.appendText("Could not open file to read configuration parameters from. Exception: " + e.getMessage() + "\n");
			return;
		}
    	
    	
    	try {
			FileOutputStream outputStream = new FileOutputStream(fileName);
			XMLEncoder encoder = new XMLEncoder(outputStream);
			encoder.writeObject(arrayList1);
			encoder.close();
			Thread.sleep(10000);
		} catch (Exception ex) {
			textArea.appendText("Exception: " + ex.getMessage() + "\n");
			return;
		} 
    }
	
    
    @FXML
    public void aboutHelp() {	
		Alert alert = new Alert(AlertType.INFORMATION);
		alert.setTitle("About Filter Analyser");
		alert.setHeaderText("Filter Analyzer v0.2");
		alert.setContentText("Content Text Here");

		TextArea textArea;
		String txt = "Filter Analyzer is a program that is used to characterize a four pole Cohn crystal ladder filter. " + 
			"It calculates the voltage gain, input impedance and output impedance as a function of frequency. " +
			"It also generates plots of voltage gain and impedance\n\n" + 
			"The software has features that allows for the optimization of inner coupling capacitors as well as termination impedances\n\n" +
			"Written by Dave Rajnauth (VE3OOI)\n" + 
			"Licensed under Creative Commons. No commercial use permitted";
		textArea = new TextArea(txt);
		textArea.setEditable(false);
		textArea.setWrapText(true);

		textArea.setMaxWidth(Double.MAX_VALUE);
		textArea.setMaxHeight(Double.MAX_VALUE);
		GridPane.setVgrow(textArea, Priority.ALWAYS);
		GridPane.setHgrow(textArea, Priority.ALWAYS);

		GridPane expContent = new GridPane();
		expContent.setMaxWidth(Double.MAX_VALUE);
		expContent.add(textArea, 0, 0);

		// Set expandable Exception into the dialog pane.
		alert.getDialogPane().setContent(expContent);

		alert.showAndWait();
    	
    }
	
	
}
