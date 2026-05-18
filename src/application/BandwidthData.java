package application;

public class BandwidthData {

	private double fc;
	private double bw;
	private double Q;
	private double iLoss;
	
	
	public BandwidthData (double fc, double bw, double iLoss) {
		this.fc = fc;
		this.bw = bw;
		this.iLoss = iLoss;
		
		if (this.bw > 0) {
			this.Q = this.fc/this.bw;
		} else {
			this.Q = 0;
		}
	}


	public double getFc() {
		return fc;
	}


	public void setFc(double fc) {
		this.fc = fc;
	}


	public double getBw() {
		return bw;
	}


	public void setBw(double bw) {
		this.bw = bw;
	}


	public double getQ() {
		return Q;
	}


	public void setQ(double q) {
		Q = q;
	}


	public double getiLoss() {
		return iLoss;
	}


	public void setiLoss(double iLoss) {
		this.iLoss = iLoss;
	}
	
	
	
}
