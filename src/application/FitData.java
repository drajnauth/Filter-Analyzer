package application;

public class FitData {
	private double rsquared;
	private double ripple;
	private double amp;
	private double sigma;
	private double mu;
	
	public FitData (double rsquared, double ripple) {
		this.rsquared = rsquared;
		this.ripple = ripple;
	}
	
	public FitData (double rsquared, double ripple, double amp, double mu, double sigma) {
		this.rsquared = rsquared;
		this.ripple = ripple;
		this.amp = amp;
		this.sigma = sigma;
		this.mu = mu;
	}

	public double getRsquared() {
		return rsquared;
	}

	public void setRsquared(double rsquared) {
		this.rsquared = rsquared;
	}


	public double getRipple() {
		return ripple;
	}

	public void setRipple(double ripple) {
		this.ripple = ripple;
	}

	public double getAmp() {
		return amp;
	}

	public void setAmp(double amp) {
		this.amp = amp;
	}

	public double getSigma() {
		return sigma;
	}

	public void setSigma(double sigma) {
		this.sigma = sigma;
	}

	public double getMu() {
		return mu;
	}

	public void setMu(double mu) {
		this.mu = mu;
	}
}
