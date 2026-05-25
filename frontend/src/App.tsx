import {
  Alert,
  Button,
  Card,
  Col,
  Divider,
  Form,
  InputNumber,
  Layout,
  Row,
  Select,
  Space,
  Spin,
  Statistic,
  Tabs,
  Typography,
} from 'antd';
import { ExperimentOutlined, LineChartOutlined } from '@ant-design/icons';
import { useEffect, useState } from 'react';
import { fetchLabInfo, runBothMethods, runSimulation } from './api';
import { Charts } from './components/Charts';
import {
  createBoundsRule,
  createUniformBoundsRule,
  minNumber,
  requiredNumber,
} from './validation';
import { DEMO_DEFAULTS, defaultRequest } from './defaults';
import type {
  DistributionType,
  GenerationMethod,
  LabInfo,
  SimulationRequest,
  SimulationResponse,
} from './types';

const { Header, Content, Footer } = Layout;
const { Title, Text, Paragraph } = Typography;

function App() {
  const [form] = Form.useForm<SimulationRequest>();
  const [labInfo, setLabInfo] = useState<LabInfo | null>(null);
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState<SimulationResponse | null>(null);
  const [both, setBoth] = useState<{ inverse: SimulationResponse; rejection: SimulationResponse } | null>(null);

  useEffect(() => {
    form.setFields([
      { name: 'searchFrom', errors: [] },
      { name: 'searchTo', errors: [] },
      { name: 'sigma', errors: [] },
    ]);
  }, [form]);

  useEffect(() => {
    fetchLabInfo().then(setLabInfo).catch(() => {
      setLabInfo({
        title: 'Лабораторная работа 1. Моделирование случайных величин с заданной плотностью распределения',
        authors: 'Сделана студентами Чибиток Д.С и Малышев И.Н группа М30-108-СВ',
        tasks: [],
      });
    });
  }, []);

  const distribution = Form.useWatch('distribution', form) as DistributionType | undefined;
  const sampleSizeWatch = Form.useWatch('sampleSize', form) ?? defaultRequest.sampleSize;
  const maxHistogramBins = Math.max(5, Number(sampleSizeWatch) || defaultRequest.sampleSize);

  const run = async (method?: GenerationMethod, compareBoth = false) => {
    let values: SimulationRequest;
    try {
      values = await form.validateFields();
    } catch {
      return;
    }
    const req = { ...defaultRequest, ...values, method: method ?? values.method };
    setLoading(true);
    try {
      if (compareBoth) {
        const data = await runBothMethods(req);
        setBoth(data);
        setResult(data.inverse);
      } else {
        const data = await runSimulation(req);
        setResult(data);
        setBoth(null);
      }
    } finally {
      setLoading(false);
    }
  };

  const numberInputProps = {
    style: { width: '100%' as const },
    step: 0.1,
    precision: 6,
    decimalSeparator: '.',
  };

  const paramFields = () => {
    if (distribution === 'EXPONENTIAL') {
      return (
        <Col span={8}>
          <Form.Item
            name="lambda"
            label="λ (параметр)"
            validateTrigger={['onBlur', 'onSubmit']}
            rules={[requiredNumber('λ'), minNumber(0, 'λ')]}
          >
            <InputNumber {...numberInputProps} step={0.1} />
          </Form.Item>
        </Col>
      );
    }
    if (distribution === 'UNIFORM') {
      return (
        <>
          <Col span={8}>
            <Form.Item
              name="mu"
              label="a (левая граница)"
              validateTrigger={['onBlur', 'onSubmit']}
              dependencies={['sigma']}
              rules={[requiredNumber('a'), createUniformBoundsRule(form)]}
            >
              <InputNumber {...numberInputProps} />
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item
              name="sigma"
              label="b (правая граница)"
              validateTrigger={['onBlur', 'onSubmit']}
              dependencies={['mu']}
              rules={[requiredNumber('b'), createUniformBoundsRule(form)]}
            >
              <InputNumber {...numberInputProps} />
            </Form.Item>
          </Col>
        </>
      );
    }
    return (
      <>
        <Col span={8}>
          <Form.Item
            name="mu"
            label="μ"
            validateTrigger={['onBlur', 'onSubmit']}
            rules={[requiredNumber('μ')]}
          >
            <InputNumber {...numberInputProps} />
          </Form.Item>
        </Col>
        <Col span={8}>
          <Form.Item
            name="sigma"
            label="σ"
            validateTrigger={['onBlur', 'onSubmit']}
            rules={[requiredNumber('σ'), minNumber(0, 'σ')]}
          >
            <InputNumber {...numberInputProps} />
          </Form.Item>
        </Col>
      </>
    );
  };

  const renderResult = (data: SimulationResponse) => (
    <Space direction="vertical" size="large" style={{ width: '100%' }}>
      <Row gutter={16}>
        <Col span={6}>
          <Statistic title="D_n (Колмогоров)" value={data.kolmogorovDn} precision={4} />
        </Col>
        <Col span={6}>
          <Statistic title="K_n = √n·D_n" value={data.kolmogorovKn} precision={4} />
        </Col>
        <Col span={6}>
          <Statistic title="M = max p(y)" value={data.maxPdf} precision={4} />
        </Col>
        <Col span={6}>
          <Statistic title="Интервал [a, b]" value={`[${data.lowerBound.toFixed(2)}, ${data.upperBound.toFixed(2)}]`} />
        </Col>
      </Row>
      <Charts data={data} />
    </Space>
  );

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Header style={{ display: 'flex', alignItems: 'center', padding: '0 24px' }}>
        <ExperimentOutlined style={{ fontSize: 24, color: '#fff', marginRight: 12 }} />
        <Title level={4} style={{ color: '#fff', margin: 0 }}>
          {labInfo?.title ?? 'Лабораторная работа 1'}
        </Title>
      </Header>

      <Content style={{ padding: '24px 48px', maxWidth: 1400, margin: '0 auto', width: '100%' }}>
        {labInfo && labInfo.tasks.length > 0 && (
          <Alert
            type="info"
            showIcon
            style={{ marginBottom: 24 }}
            message="Задание"
            description={
              <ul style={{ margin: 0, paddingLeft: 20 }}>
                {labInfo.tasks.map((t, i) => (
                  <li key={i}>{t}</li>
                ))}
              </ul>
            }
          />
        )}

        <Card title="Параметры моделирования">
          <Form
            form={form}
            layout="vertical"
            initialValues={defaultRequest}
            validateTrigger={['onBlur', 'onSubmit']}
          >
            <Row gutter={16}>
              <Col span={8}>
                <Form.Item name="distribution" label="Распределение">
                  <Select
                    onChange={(value: DistributionType) => {
                      const preset = DEMO_DEFAULTS[value];
                      const method = form.getFieldValue('method') as GenerationMethod | undefined;
                      form.setFieldsValue({
                        ...preset,
                        method: method ?? preset.method,
                      });
                      form.setFields([
                        { name: 'sigma', errors: [] },
                        { name: 'mu', errors: [] },
                        { name: 'lambda', errors: [] },
                        { name: 'searchFrom', errors: [] },
                        { name: 'searchTo', errors: [] },
                      ]);
                    }}
                    options={[
                      { value: 'NORMAL', label: 'Нормальное N(μ, σ²)' },
                      { value: 'EXPONENTIAL', label: 'Экспоненциальное Exp(λ)' },
                      { value: 'UNIFORM', label: 'Равномерное U[a, b]' },
                    ]}
                  />
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item name="method" label="Метод генерации">
                  <Select
                    options={[
                      { value: 'INVERSE', label: 'Метод обратной функции' },
                      { value: 'REJECTION', label: 'Метод исключения' },
                    ]}
                  />
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item name="sampleSize" label="Размер выборки n">
                  <InputNumber style={{ width: '100%' }} min={10} max={10000} />
                </Form.Item>
              </Col>
              {paramFields()}
              <Col span={8}>
                <Form.Item
                  name="searchFrom"
                  label="Поиск границ: от"
                  dependencies={['searchTo']}
                  rules={[requiredNumber('левую границу'), createBoundsRule(form)]}
                >
                  <InputNumber {...numberInputProps} step={0.5} />
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item
                  name="searchTo"
                  label="Поиск границ: до"
                  dependencies={['searchFrom']}
                  rules={[requiredNumber('правую границу'), createBoundsRule(form)]}
                >
                  <InputNumber {...numberInputProps} step={0.5} />
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item
                  name="step"
                  label="Шаг Δy"
                  rules={[requiredNumber('шаг Δy'), minNumber(0, 'шаг Δy')]}
                >
                  <InputNumber {...numberInputProps} step={0.001} />
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item
                  name="epsilon"
                  label="Порог ε"
                  rules={[requiredNumber('порог ε'), minNumber(0, 'порог ε')]}
                >
                  <InputNumber {...numberInputProps} step={0.0001} />
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item
                  name="histogramBins"
                  label="Число интервалов гистограммы"
                  tooltip={`Не больше размера выборки n (сейчас до ${maxHistogramBins})`}
                >
                  <InputNumber style={{ width: '100%' }} min={5} max={maxHistogramBins} />
                </Form.Item>
              </Col>
            </Row>

            <Space wrap>
              <Button type="primary" icon={<LineChartOutlined />} loading={loading} onClick={() => run()}>
                Запустить симуляцию
              </Button>
              <Button loading={loading} onClick={() => run(undefined, true)}>
                Сравнить оба метода
              </Button>
              <Button
                onClick={() => {
                  const dist = (form.getFieldValue('distribution') as DistributionType) ?? 'NORMAL';
                  const method = form.getFieldValue('method') as GenerationMethod | undefined;
                  form.setFieldsValue({
                    ...DEMO_DEFAULTS[dist],
                    method: method ?? DEMO_DEFAULTS[dist].method,
                  });
                  form.setFields([
                    { name: 'sigma', errors: [] },
                    { name: 'mu', errors: [] },
                    { name: 'lambda', errors: [] },
                    { name: 'searchFrom', errors: [] },
                    { name: 'searchTo', errors: [] },
                  ]);
                }}
              >
                Сбросить к демо-параметрам
              </Button>
            </Space>
          </Form>
        </Card>

        <Divider />

        <Spin spinning={loading}>
          {both ? (
            <Tabs
              items={[
                {
                  key: 'inverse',
                  label: 'Метод обратной функции',
                  children: renderResult(both.inverse),
                },
                {
                  key: 'rejection',
                  label: 'Метод исключения',
                  children: renderResult(both.rejection),
                },
              ]}
            />
          ) : (
            result && (
              <Card
                title={
                  <Space>
                    <Text strong>{result.methodLabel}</Text>
                    <Text type="secondary">— {result.distributionLabel}</Text>
                  </Space>
                }
              >
                {renderResult(result)}
              </Card>
            )
          )}
        </Spin>
      </Content>

      <Footer style={{ textAlign: 'center', background: '#f0f2f5' }}>
        <Paragraph style={{ margin: 0 }}>
          <Text strong>{labInfo?.title}</Text>
        </Paragraph>
        <Text type="secondary">{labInfo?.authors}</Text>
      </Footer>
    </Layout>
  );
}

export default App;
