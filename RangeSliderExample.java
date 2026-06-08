import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

public class RangeSliderExample extends JFrame implements ChangeListener {
    private JSlider slider1, slider2;
    private JLabel label;

    public RangeSliderExample() {
        setTitle("缺口滑块示例");
        setSize(400, 200);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        slider1 = new JSlider(0, 100, 25);
        slider2 = new JSlider(0, 100, 75);
        label = new JLabel("选择范围: " + slider1.getValue() + " - " + slider2.getValue());

        slider1.setMajorTickSpacing(10);
        slider1.setPaintTicks(true);
        slider1.addChangeListener(this);

        slider2.setMajorTickSpacing(10);
        slider2.setPaintTicks(true);
        slider2.addChangeListener(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(slider1);
        panel.add(slider2);
        panel.add(label);

        add(panel);
    }

    @Override
    public void stateChanged(ChangeEvent e) {
        if (e.getSource() == slider1 || e.getSource() == slider2) {
            label.setText("选择范围: " + slider1.getValue() + " - " + slider2.getValue());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RangeSliderExample frame = new RangeSliderExample();
            frame.setVisible(true);
        });
    }
}